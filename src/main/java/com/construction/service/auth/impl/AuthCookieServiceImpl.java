package com.construction.service.auth.impl;

import com.construction.config.properties.JwtProperties;
import com.construction.constant.AppConstants;
import com.construction.dto.common.ApiResponse;
import com.construction.dto.response.auth.JwtResponse;
import com.construction.service.auth.AuthCookieService;
import com.construction.utils.JwtUtil;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Component
@RequiredArgsConstructor
@Slf4j
public class AuthCookieServiceImpl implements AuthCookieService {
    private final JwtProperties jwtProperties;

    @Value("${app.security.cookie.access-token-name:CMP_ACCESS_TOKEN}")
    private String accessTokenName;

    @Value("${app.security.cookie.refresh-token-name:CMP_REFRESH_TOKEN}")
    private String refreshTokenName;

    @Value("${app.security.cookie.secure:true}")
    private boolean secure;

    @Value("${app.security.cookie.same-site:Lax}")
    private String sameSite;

    public String getAccessToken(HttpServletRequest request, JwtUtil jwtUtil) {
        String headerToken = jwtUtil.getTokenHeader(request, AppConstants.TOKEN_TYPE_BEARER);
        return headerToken != null ? headerToken : getCookieValue(request, accessTokenName);
    }

    public String getCookieAccessToken(HttpServletRequest request) {
        return getCookieValue(request, accessTokenName);
    }

    public String getRefreshToken(HttpServletRequest request) {
        return getCookieValue(request, refreshTokenName);
    }

    public void addTokenCookies(HttpServletResponse response, String accessToken, String refreshToken) {
        addCookie(response, accessTokenName, accessToken, jwtProperties.getRefreshTokenExpiration());
        addCookie(response, refreshTokenName, refreshToken, jwtProperties.getRefreshTokenExpiration());
    }

    public void clearTokenCookies(HttpServletResponse response) {
        addCookie(response, accessTokenName, "", 0);
        addCookie(response, refreshTokenName, "", 0);
    }

    private String getCookieValue(HttpServletRequest request, String name) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return null;
        }
        return Arrays.stream(cookies)
                .filter(cookie -> name.equals(cookie.getName()))
                .map(Cookie::getValue)
                .findFirst()
                .orElse(null);
    }

    private void addCookie(HttpServletResponse response, String name, String value, long maxAgeMillis) {
        ResponseCookie cookie = ResponseCookie.from(name, value)
                .httpOnly(true)
                .secure(secure)
                .sameSite(sameSite)
                .path("/")
                .maxAge(-1)
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }

    public void writeTokenCookies(JwtResponse response,
                                  HttpServletResponse httpResponse) {
        addTokenCookies(httpResponse, response.getAccessToken(), response.getRefreshToken());
    }

    public void clearToken(ApiResponse<JwtResponse> apiResponse) {
        apiResponse.getData().setAccessToken(null);
        apiResponse.getData().setRefreshToken(null);
    }

}
