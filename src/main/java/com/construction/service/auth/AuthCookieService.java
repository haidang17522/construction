package com.construction.service.auth;

import com.construction.dto.common.ApiResponse;
import com.construction.dto.response.auth.JwtResponse;
import com.construction.utils.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Service;


@Service("authCookieService")
public interface AuthCookieService {
    String getAccessToken(HttpServletRequest request, JwtUtil jwtUtil);

    String getCookieAccessToken(HttpServletRequest request);

    String getRefreshToken(HttpServletRequest request);

    void addTokenCookies(HttpServletResponse response, String accessToken, String refreshToken);

    void clearTokenCookies(HttpServletResponse response);

    void writeTokenCookies(JwtResponse response, HttpServletResponse httpResponse);

    void clearToken(ApiResponse<JwtResponse> apiResponse);
}
