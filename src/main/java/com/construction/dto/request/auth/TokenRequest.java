package com.construction.dto.request.auth;


import com.construction.validation.annotation.NotBlankField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Request payload to refresh JWT token")
public class TokenRequest {
    @NotBlankField(fieldName = "accessToken")
    private String accessToken;

    @Schema(description = "Valid refresh token issued previously", example = "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJhZG1pbjAxIi...")
    @NotBlankField(fieldName = "refreshToken")
    private String refreshToken;
}
