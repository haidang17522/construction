package com.construction.config.security;

import com.construction.constant.ErrorCode;
import com.construction.dto.common.ApiErrorDTO;
import com.construction.dto.common.CustomUserDetails;
import com.construction.dto.common.ErrorResponse;
import com.construction.dto.common.TraceDTO;
import com.construction.service.auth.ApiPermissionService;
import com.construction.utils.JwtUtil;
import com.construction.utils.TraceUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.List;
import java.util.Objects;

@Slf4j
@Component
@RequiredArgsConstructor
public class RbacAuthorizationFilter extends OncePerRequestFilter {
    private final ApiPermissionService apiPermissionService;
    private final JwtUtil jwtUtil;
    private final ObjectMapper objectMapper;

    @Value("${app.security.enabled:true}")
    private boolean securityEnabled;

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                    @NonNull HttpServletResponse response,
                                    @NonNull FilterChain chain) throws ServletException, IOException {
        if (!securityEnabled || jwtUtil.isWhitelistedApiKey(request) || jwtUtil.isMonitoringIpWhitelisted(request)) {
            chain.doFilter(request, response);
            return;
        }

        String method = request.getMethod();
        String path = request.getRequestURI().substring(request.getContextPath().length());

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || authentication.getName() == null) {
            writeForbidden(response, request);
            return;
        }

        CustomUserDetails principal = (CustomUserDetails) authentication.getPrincipal();

        List<String> roles = authentication.getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority).filter(Objects::nonNull)
                .map(role -> role.replaceFirst("^ROLE_", ""))
                .toList();

        if (principal == null) {
            writeForbidden(response, request);
            return;
        }
        boolean hasPermission = apiPermissionService.hasAccess(principal.getUsername(), roles, method, path);
        if (!hasPermission) {
            writeForbidden(response, request);
            return;
        }
        chain.doFilter(request, response);
    }

    private void writeForbidden(HttpServletResponse response, HttpServletRequest request) throws IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);

        TraceDTO traceInfo = TraceUtil.getTraceInfoFromRequest(request);
        ErrorResponse<ApiErrorDTO> apiResponse = ErrorResponse.errorFromDB(traceInfo,
                request,
                ErrorCode.CMN_FORBIDDEN.getCode(),
                ErrorCode.CMN_FORBIDDEN.getMessage(),
                ErrorCode.CMN_FORBIDDEN.getMessage());
        objectMapper.writeValue(response.getWriter(), apiResponse);
    }

}
