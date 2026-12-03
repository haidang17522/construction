package com.construction.controller.auth;

import com.construction.constant.AppConstants;
import com.construction.dto.common.ApiResponse;
import com.construction.dto.request.auth.EncryptPasswordRequest;
import com.construction.dto.request.auth.LoginRequest;
import com.construction.dto.request.auth.LogoutRequest;
import com.construction.dto.request.auth.RefreshTokenRequest;
import com.construction.dto.response.MenuResponse;
import com.construction.dto.response.auth.JwtResponse;
import com.construction.dto.response.oauth.EncryptPasswordResponse;
import com.construction.exception.BusinessException;
import com.construction.service.auth.AuthService;
import com.construction.service.rsa.RSAService;
import com.construction.utils.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Enumeration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final RSAService rsaService;
    private final JwtUtil jwtUtil;

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<JwtResponse>> login(@Valid @RequestBody LoginRequest request) throws BusinessException {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/refresh-token")
    public ResponseEntity<ApiResponse<JwtResponse>> refreshToken(
            @Valid @RequestBody RefreshTokenRequest request, HttpServletRequest httpRequest) {
        String accessToken = jwtUtil.getTokenHeader(httpRequest, AppConstants.TOKEN_TYPE_BEARER);
        JwtResponse jwtResponse = authService.refreshToken(request, accessToken, httpRequest);
        ApiResponse<JwtResponse> response = ApiResponse.success(jwtResponse);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<String>> logout(@RequestBody(required = false) LogoutRequest request,
                                                      HttpServletRequest httpRequest) {
        authService.logout(request, httpRequest);
        ApiResponse<String> response = ApiResponse.success("Logged out");
        return ResponseEntity.ok(response);
    }

    @GetMapping("/public-key")
    public ResponseEntity<ApiResponse<String>> publicKey() {
        ApiResponse<String> response = ApiResponse.success(rsaService.getPublicKeyString());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/module")
    public ResponseEntity<ApiResponse<List<MenuResponse>>> getModule() {
      ApiResponse<List<MenuResponse>> responses = ApiResponse.success(authService.getModule());
      return ResponseEntity.ok(responses);
    }

    @PostMapping("/encrypt-password")
    public ResponseEntity<ApiResponse<EncryptPasswordResponse>> exchangeAzureCode(
            @Valid @RequestBody EncryptPasswordRequest request) {
        return ResponseEntity.ok(ApiResponse.success(authService.encryptPassword(request)));
    }

    @GetMapping("/debug-ip")
    public Map<String, String> debugIp(HttpServletRequest request) {
        Map<String, String> headers = new LinkedHashMap<>();
        Enumeration<String> names = request.getHeaderNames();
        while (names.hasMoreElements()) {
            String name = names.nextElement();
            headers.put(name, request.getHeader(name));
        }
        headers.put("__remoteAddr", request.getRemoteAddr());
        return headers;
    }

}
