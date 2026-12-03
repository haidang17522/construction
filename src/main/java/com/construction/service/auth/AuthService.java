package com.construction.service.auth;

import com.construction.dao.model.User;
import com.construction.dto.common.ApiResponse;
import com.construction.dto.request.auth.EncryptPasswordRequest;
import com.construction.dto.request.auth.LoginRequest;
import com.construction.dto.request.auth.LogoutRequest;
import com.construction.dto.request.auth.RefreshTokenRequest;
import com.construction.dto.response.MenuResponse;
import com.construction.dto.response.auth.JwtResponse;
import com.construction.dto.response.auth.TokenPayload;
import com.construction.dto.response.oauth.EncryptPasswordResponse;
import com.construction.exception.BusinessException;
import com.construction.info.ResourcePermissionInfo;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;


@Service("authService")
public interface AuthService {
    ApiResponse<JwtResponse> login(LoginRequest request) throws BusinessException;

    JwtResponse refreshToken(RefreshTokenRequest refreshToken, String accessToken, HttpServletRequest httpRequest);

    List<ResourcePermissionInfo> findPermissionsWithResourceByUsername(String username);

    TokenPayload extractPayload(String token);

    void logout(LogoutRequest logoutRequest, HttpServletRequest httpRequest);

    List<MenuResponse> getModule();

    ApiResponse<JwtResponse> buildJwtResponse(User user);

    ApiResponse<JwtResponse> buildJwtResponse(User user, Map<String, Object> oauthClaims);


    void addBlackListToken(Claims claims, String token);

    EncryptPasswordResponse encryptPassword(EncryptPasswordRequest request);
}
