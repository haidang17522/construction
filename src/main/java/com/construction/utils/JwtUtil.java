package com.construction.utils;

import com.construction.config.properties.JwtProperties;
import com.construction.config.properties.SecurityWhitelistProperties;
import com.construction.constant.AppConstants;
import com.construction.constant.ErrorCode;
import com.construction.constant.SystemParamKeys;
import com.construction.exception.BusinessException;
import com.construction.service.systemparam.SystemParamService;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SecurityException;
import jakarta.annotation.PostConstruct;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.boot.configurationprocessor.json.JSONObject;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.stereotype.Component;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Base64;
import java.util.Date;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
@Component
@Slf4j
public class JwtUtil {
    private final JwtProperties jwtProperties;
    private final SecurityWhitelistProperties whitelistProperties;
    private final SystemParamService systemParamService;

    private List<PathPatternRequestMatcher> whitelistTokenMatchers;
    private List<PathPatternRequestMatcher> whitelistApiKeyMatchers;
    private List<PathPatternRequestMatcher> maintenanceApiMatchers;
    private List<PathPatternRequestMatcher> monitoringEndpointMatchers;
    private List<String> monitoringWhitelistIps;

    @PostConstruct
    public void init() {
        whitelistTokenMatchers = whitelistProperties.getWhitelistToken()
                .stream()
                .map(pattern -> PathPatternRequestMatcher.withDefaults().matcher(
                        pattern.startsWith("/") ? pattern : "/" + pattern))
                .toList();

        whitelistApiKeyMatchers = whitelistProperties.getWhitelistApiKey()
                .stream()
                .map(pattern -> PathPatternRequestMatcher.withDefaults().matcher(
                        pattern.startsWith("/") ? pattern : "/" + pattern))
                .toList();

        monitoringEndpointMatchers = whitelistProperties.getMonitoringWhitelistEndpoints().stream()
                .map(pattern -> PathPatternRequestMatcher.withDefaults().matcher(
                        pattern.startsWith("/") ? pattern : "/" + pattern))
                .toList();

        monitoringWhitelistIps = whitelistProperties.getMonitoringWhitelistIps().stream()
                .map(String::trim)
                .filter(StringUtils::isNotBlank)
                .toList();
    }

    public boolean isWhitelistedToken(HttpServletRequest request) {
        return whitelistTokenMatchers.stream()
                .anyMatch(matcher -> matcher.matches(request));
    }

    public boolean isWhitelistedApiKey(HttpServletRequest request) {
        return whitelistApiKeyMatchers.stream()
                .anyMatch(matcher -> matcher.matches(request));
    }


    public boolean isMonitoringIpWhitelisted(HttpServletRequest request) {
        String clientIp = RequestContextUtil.getClientIp();
        return monitoringEndpointMatchers.stream().anyMatch(matcher -> matcher.matches(request))
                && monitoringWhitelistIps.contains(clientIp);
    }

    public boolean isMaintainedSystem(HttpServletRequest request) {
        String systemMode = systemParamService.getValueByKey(SystemParamKeys.ENABLE_SYSTEM);

        return !StringUtils.equals(systemMode, AppConstants.MODE_ON)
                && maintenanceApiMatchers.stream().anyMatch(matcher -> matcher.matches(request));
    }

    private String generateTokenBindingWithSessionId(
            String tokenId,
            String username,
            Long userId,
            Long tokenVersion,
            List<String> roles,
            long expireMs
    ) {
        Key key = Keys.hmacShaKeyFor(jwtProperties.getSecret().getBytes(StandardCharsets.UTF_8));
        long nowMillis = System.currentTimeMillis();
        log.info("Generating token for user: {} issued at {} expire at  {}", username, new Date(nowMillis), new Date(nowMillis + expireMs));
        return Jwts.builder()
                .id(tokenId)
                .subject(username)
                .claim("roles", roles)
                .claim("userId", userId)
                .claim("tokenVersion", tokenVersion)
                .issuedAt(new Date(nowMillis))
                .expiration(new Date(nowMillis + expireMs))         // ★ Không double cộng
                .signWith(key)
                .compact();
    }

    private String generateRefreshTokenBindingWithSessionId(
            String tokenId,
            String username,
            Long userId,
            long expireMs
    ) {
        Key key = Keys.hmacShaKeyFor(jwtProperties.getSecret().getBytes(StandardCharsets.UTF_8));

        long nowMillis = System.currentTimeMillis();
        log.info("Generating Refresh Token for user: {} issued at {} expire at  {}", username, new Date(nowMillis), new Date(nowMillis + expireMs));
        return Jwts.builder()
                .id(tokenId)
                .subject(username)
                .claim("userId", userId)
                .issuedAt(new Date(nowMillis))
                .expiration(new Date(nowMillis + expireMs))
                .signWith(key)
                .compact();
    }


    public String generateToken(String tokenId, String subject, Map<String, Object> claims) {
        long expireMs = jwtProperties.getExpiration();
        long nowMillis = System.currentTimeMillis();
        long expireTime = nowMillis + expireMs;

        Object expireAzureToken = claims.get(AppConstants.KEY_SSO_EXPIRE_TOKEN);

        if (expireAzureToken instanceof Long number) {
            expireTime = number * 1000L;
            claims.remove(AppConstants.KEY_SSO_EXPIRE_TOKEN);
        }

        Key key = Keys.hmacShaKeyFor(jwtProperties.getSecret().getBytes(StandardCharsets.UTF_8));
        return Jwts.builder()
                .id(tokenId)
                .subject(subject)
                .claims(claims)
                .issuedAt(new Date(nowMillis))
                .expiration(new Date(expireTime))
                .signWith(key)
                .compact();
    }

    public String generateRefresh(String tokenId, String subject, Map<String, Object> claims) {
        long expireMs = jwtProperties.getRefreshTokenExpiration();
        Key key = Keys.hmacShaKeyFor(jwtProperties.getSecret().getBytes(StandardCharsets.UTF_8));
        long nowMillis = System.currentTimeMillis();
        return Jwts.builder()
                .id(tokenId)
                .subject(subject)
                .claims(claims)
                .issuedAt(new Date(nowMillis))
                .expiration(new Date(nowMillis + expireMs))
                .signWith(key)
                .compact();
    }


    /**
     * getTokenHeader: Lay token tu header Authorization, neu co va dung dinh dang "<type> <token>"
     *
     * @param request
     * @param tokenType
     * @return
     */
    public String getTokenHeader(HttpServletRequest request, String tokenType) {
        String headerAuth = request.getHeader("Authorization");

        return getMatchesHeader(tokenType, headerAuth);
    }

    public String getTokenHeader(HttpServletRequest request, String headerKey, String tokenType) {
        String headerAuth = request.getHeader(headerKey);

        return getMatchesHeader(tokenType, headerAuth);
    }

    private static String getMatchesHeader(String tokenType, String headerAuth) {
        if (StringUtils.isBlank(headerAuth)) {
            return null;
        }
        String prefix = tokenType + " ";
        if (headerAuth.regionMatches(true, 0, prefix, 0, prefix.length())) {
            return headerAuth.substring(prefix.length()).trim();
        }
        return null;
    }

    /**
     * Generate access token theo cấu hình trong app properties
     */
    public String generateAccessToken(String tokenId, String username, List<String> roles, Long userId, Long tokenVersion) {
        return generateToken(tokenId, username, Map.of(
                "roles", roles,
                "userId", userId,
                "tokenVersion", tokenVersion
        ));
    }

    /**
     * Generate refresh token theo cấu hình trong app properties
     */
    public String generateRefreshToken(String tokenId, String username, Long userId) {
        return generateRefresh(tokenId, username, Map.of(
                "userId", userId
        ));
    }

    /**
     * Validate token và trả về claims
     */

    public Claims getClaims(String token) {
        if (StringUtils.isEmpty(token)) {
            throw new BusinessException(ErrorCode.ATH_TOKEN_INVALID);
        }
        try {
            SecretKey key = Keys.hmacShaKeyFor(jwtProperties.getSecret().getBytes(StandardCharsets.UTF_8));
            return Jwts.parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (ExpiredJwtException e) {
            log.error("[{}]>>>  JwtUtil.getClaims()  ERROR: {}", TraceUtil.getRequestId(), e.getMessage(), e);
            throw new BusinessException(ErrorCode.ATH_TOKEN_BLACKLISTED);
        } catch (MalformedJwtException | UnsupportedJwtException | IllegalArgumentException | SecurityException e) {
            log.error("[{}]>>>  JwtUtil.getClaims()  ERROR: {}", TraceUtil.getRequestId(), e.getMessage(), e);
            throw new BusinessException(ErrorCode.ATH_TOKEN_INVALID);
        } catch (Exception e) {
            log.error("[{}]>>>  JwtUtil.getClaims()  ERROR: {}", TraceUtil.getRequestId(), e.getMessage(), e);
            throw new BusinessException(ErrorCode.CMN_INTERNAL_ERROR);
        }
    }

    public Claims getClaimsIgnoreExpired(String token) {
        try {
            SecretKey key = Keys.hmacShaKeyFor(jwtProperties.getSecret().getBytes(StandardCharsets.UTF_8));
            return Jwts.parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();

        } catch (ExpiredJwtException ex) {
            return ex.getClaims();
        } catch (MalformedJwtException | UnsupportedJwtException | IllegalArgumentException | SecurityException e) {
            log.error("[{}]>>>  JwtUtil.getClaimsIgnoreExpired()  ERROR: {}", TraceUtil.getRequestId(), e.getMessage(), e);
            throw new BusinessException(ErrorCode.ATH_TOKEN_INVALID);
        } catch (Exception e) {
            log.error("[{}]>>>  JwtUtil.getClaimsIgnoreExpired()  ERROR: {}", TraceUtil.getRequestId(), e.getMessage(), e);
            throw new BusinessException(ErrorCode.CMN_INTERNAL_ERROR);
        }
    }

    /**
     * Lấy username từ token
     */
    public String getUsernameFromToken(String token) {
        return getClaims(token).getSubject();
    }

    /**
     * Lấy roles từ token
     */
    @SuppressWarnings("unchecked")
    public List<String> getRolesFromToken(String token) {
        return (List<String>) getClaims(token).get("roles");
    }

    /**
     * Kiểm tra token đã hết hạn chưa
     *
     * @param token JWT token
     * @return true nếu expired, false nếu còn hiệu lực
     */
    public boolean isTokenExpired(String token) {
        try {
            Claims claims = getClaims(token);
            Date expiration = claims.getExpiration();
            return expiration.before(new Date());
        } catch (JwtException | IllegalArgumentException e) {
            // Token không hợp lệ → coi như expired

            return true;
        }
    }

    /**
     * Lấy giá trị từ JWT token theo key
     *
     * @param token JWT token dạng "header.payload.signature"
     * @param key   Tên key trong payload (ví dụ: "sub", "userId", "role")
     * @return Giá trị của key hoặc null nếu không có
     */
    public static String getClaim(String token, String key) {
        try {
            String[] parts = token.split("\\.");
            if (parts.length < 2) {
                throw new IllegalArgumentException(ErrorCode.CMN_UNVERIFIED_TOKEN.getCode());
            }

            // Decode payload
            String payload = new String(Base64.getUrlDecoder().decode(parts[1]));
            JSONObject json = new JSONObject(payload);

            return json.optString(key, null);
        } catch (Exception e) {
            log.error(">>> Error JwtTokenProvider getClaim() Error: ", e);
            return null;
        }
    }

    public static Claims getClaim(String jwt) {
        try {
            String[] parts = jwt.split("\\.");
            String payload = new String(Base64.getUrlDecoder().decode(parts[1]));

            ObjectMapper mapper = new ObjectMapper();
            Map<String, Object> map = mapper.readValue(payload, new TypeReference<>() {
            });
            return Jwts.claims().add(map).build();
        } catch (Exception e) {
            log.error(">>> Error JwtTokenProvider getClaim() Error: ", e);
            return null;
        }
    }

}
