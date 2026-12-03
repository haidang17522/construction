package com.construction.config.security.filter;

import com.construction.config.security.TokenRefreshCoordinator;
import com.construction.constant.AppConstants;
import com.construction.constant.ErrorCode;
import com.construction.constant.SystemParamKeys;
import com.construction.dto.common.ApiErrorDTO;
import com.construction.dto.common.CustomUserDetails;
import com.construction.dto.common.ErrorResponse;
import com.construction.dto.common.TraceDTO;
import com.construction.dto.request.auth.RefreshTokenRequest;
import com.construction.dto.response.auth.JwtResponse;
import com.construction.exception.BusinessException;
import com.construction.exception.UnauthorizedClientException;
import com.construction.service.auth.AuthCacheService;
import com.construction.service.auth.AuthCookieService;
import com.construction.service.auth.AuthService;
import com.construction.service.systemparam.SystemParamService;
import com.construction.utils.JwtUtil;
import com.construction.utils.TraceUtil;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;

@Component
@Slf4j
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {
    @Value("${app.security.enabled:true}")
    private boolean securityEnabled;

    private final JwtUtil jwtUtil;
    private final UserDetailsService userDetailsService;
    private final SystemParamService systemParamService;
    private final ObjectMapper objectMapper;
    private final AuthCacheService authCacheService;
    private final AuthService authService;
    private final AuthCookieService authCookieService;
    private final TokenRefreshCoordinator tokenRefreshCoordinator;

    private record RefreshResult(Claims claims, String newAccessToken) {
    }

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                    @NonNull HttpServletResponse response,
                                    @NonNull FilterChain filterChain) throws IOException, jakarta.servlet.ServletException {

        if (jwtUtil.isMaintainedSystem(request)) {
            writeUnderMaintenance(response, request, "Authorization", ErrorCode.SYSTEM_MAINTENANCE);
            return;
        }

        if (!securityEnabled) {
            filterChain.doFilter(request, response);
            return;
        }

        if (jwtUtil.isWhitelistedToken(request)) {
            filterChain.doFilter(request, response);
            return;
        }

        if (jwtUtil.isMonitoringIpWhitelisted(request)) {
            filterChain.doFilter(request, response);
            return;
        }

        String headerToken = jwtUtil.getTokenHeader(request, AppConstants.TOKEN_TYPE_BEARER);
        boolean tokenFromCookie = StringUtils.isBlank(headerToken);
        String token = tokenFromCookie ? authCookieService.getCookieAccessToken(request) : headerToken;
        String refreshToken = authCookieService.getRefreshToken(request);

        try {
            log.info("Uri: {}", request.getRequestURI());
            if (StringUtils.isBlank(token) && StringUtils.isBlank(refreshToken)) {
                writeUnauthorized(response, request, "Authorization", ErrorCode.ATH_TOKEN_INVALID);
                return;
            }
            Claims claims;
            try {
                claims = jwtUtil.getClaims(token);
            } catch (BusinessException ex) {
                if (ErrorCode.ATH_TOKEN_BLACKLISTED.equals(ex.getErrorCode()) && tokenFromCookie && StringUtils.isNotBlank(refreshToken)) {
                    log.info("Cookie access token expired, attempting silent refresh");
                    RefreshResult result = performRefreshUnderLock(token, refreshToken, request, response);
                    claims = result.claims();
                    token = result.newAccessToken();
                } else {
                    throw ex;
                }
            }
            String username = claims.getSubject();
            Object rolesClaim = claims.get("roles");
            Long userId = claims.get("userId", Long.class);
            Long tokenVersion = claims.get("tokenVersion", Long.class);
            Long currentTokenVersion = authCacheService.getTokenVersion(userId);
            if (authCacheService.isTokenBlacklisted(claims.getId())) {
                throw new BusinessException(ErrorCode.ATH_TOKEN_BLACKLISTED);
            }
            if (!Objects.equals(tokenVersion, currentTokenVersion)) {
                log.info("[{}]>>> Jwt token is expired or invalid, adding to blacklist. claims={}, tokenId={}",
                        TraceUtil.getRequestId(), claims, claims.getId());
                authService.addBlackListToken(claims, token);
                throw new BusinessException(ErrorCode.ATH_TOKEN_EXPIRED);
            }
            // Build authorities
            List<GrantedAuthority> authorities = buildAuthorities(rolesClaim);

            // Build principle
            UserDetails userDetails;

            String checkUserInfoFlag = systemParamService.getValueByKey(SystemParamKeys.CHECK_USER_INFO_FLAG);
            if (AppConstants.YES_FLAG.equalsIgnoreCase(checkUserInfoFlag)) {
                userDetails = userDetailsService.loadUserByUsername(username);
            } else {
                userDetails = CustomUserDetails.builder()
                        .username(username)
                        .userId(userId)
                        .build();
            }

            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(userDetails, null, authorities);

            authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
            SecurityContextHolder.getContext().setAuthentication(authentication);
            filterChain.doFilter(request, response);
        } catch (BusinessException e) {
            log.error(">>>JwtAuthFilter BusinessException: {}", e.getMessage(), e);
            writeUnauthorized(response, request, "Authorization", e);
        } catch (JwtException | IllegalArgumentException | UnauthorizedClientException e) {
            log.error(">>>JwtAuthFilter JWT validation failed: {}", e.getMessage(), e);
            writeUnauthorized(response, request, "Invalid or expired token", ErrorCode.CMN_EXPIRED_TOKEN);
        } catch (Exception e) {
            log.error(">>>JwtAuthFilter Not Found Authorization With Bearer Header", e);
            writeUnauthorized(response, request, "Authorization header", ErrorCode.CMN_UNVERIFIED_TOKEN);
        }
    }

    private RefreshResult performRefreshUnderLock(String expiredToken, String refreshToken,
                                                  HttpServletRequest request, HttpServletResponse response) {
        String refreshJti = jwtUtil.getClaims(refreshToken).getId();
        Long userId = jwtUtil.getClaimsIgnoreExpired(expiredToken).get("userId", Long.class);

        JwtResponse jwtResponse = tokenRefreshCoordinator.getOrRefresh(userId, refreshJti, () -> {
            RefreshTokenRequest req = new RefreshTokenRequest();
            req.setRefreshToken(refreshToken);
            return authService.refreshToken(req, expiredToken, request);
        });

        authCookieService.writeTokenCookies(jwtResponse, response);
        Claims newClaims = jwtUtil.getClaims(jwtResponse.getAccessToken());
        return new RefreshResult(newClaims, jwtResponse.getAccessToken());
    }

    private void writeUnauthorized(HttpServletResponse response,
                                   HttpServletRequest request,
                                   String target,
                                   ErrorCode errorCode) throws IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);

        TraceDTO traceInfo = TraceUtil.getTraceInfoFromRequest(request);
        ErrorResponse<ApiErrorDTO> apiResponse =
                ErrorResponse.errorFromDB(traceInfo, request, errorCode.getCode(), errorCode.getMessage(), target);

        objectMapper.writeValue(response.getWriter(), apiResponse);
    }

    private void writeUnderMaintenance(HttpServletResponse response,
                                       HttpServletRequest request,
                                       String target,
                                       ErrorCode errorCode) throws IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.setStatus(HttpServletResponse.SC_SERVICE_UNAVAILABLE);

        TraceDTO traceInfo = TraceUtil.getTraceInfoFromRequest(request);
        ErrorResponse<ApiErrorDTO> apiResponse =
                ErrorResponse.errorFromDB(traceInfo, request, errorCode.getCode(), errorCode.getMessage(), target);

        objectMapper.writeValue(response.getWriter(), apiResponse);
    }

    private void writeUnauthorized(HttpServletResponse response,
                                   HttpServletRequest request,
                                   String target,
                                   BusinessException e) throws IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);

        TraceDTO traceInfo = TraceUtil.getTraceInfoFromRequest(request);
        ErrorResponse<ApiErrorDTO> apiResponse =
                ErrorResponse.errorFromDB(traceInfo, request, e.getStatusCode(), e.getMessageKey(), target);

        objectMapper.writeValue(response.getWriter(), apiResponse);
    }

    private List<GrantedAuthority> buildAuthorities(Object rolesClaim) {
        List<GrantedAuthority> authorities = new ArrayList<>();
        if (rolesClaim instanceof Collection<?>) {
            for (Object r : (Collection<?>) rolesClaim) {
                String roleName = "ROLE_" + r;
                authorities.add(new SimpleGrantedAuthority(roleName));
            }
        }
        return authorities;
    }
}
