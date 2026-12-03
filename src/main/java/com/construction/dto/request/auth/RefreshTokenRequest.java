package com.construction.dto.request.auth;


import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Request payload to refresh JWT token")
public class RefreshTokenRequest {

    @Schema(description = "Valid refresh token issued previously", example = "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJhZG1pbjAxIi...")
    private String refreshToken;
}
