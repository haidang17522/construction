package com.construction.dto.response.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Timestamp;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Response containing JWT access token and refresh token")
public class JwtResponse {
    public JwtResponse(String tokenType, String accessToken, String refreshToken,
                       Timestamp accessTokenExpireAt) {
        this.tokenType = tokenType;
        this.accessToken = accessToken;
        this.refreshToken = refreshToken;
        this.accessTokenExpireAt = accessTokenExpireAt;
    }

    public JwtResponse(String jit, String tokenType, String accessToken, String refreshToken,
                       Timestamp accessTokenExpireAt, String fullName) {
        this.jit = jit;
        this.tokenType = tokenType;
        this.accessToken = accessToken;
        this.refreshToken = refreshToken;
        this.accessTokenExpireAt = accessTokenExpireAt;
        this.fullName = fullName;
    }

    private String jit;
    private String tokenType = "Bearer";
    private String accessToken;
    private String refreshToken;
    private Timestamp accessTokenExpireAt;
    private String fullName;
    private Boolean showVersionDropdown;
}
