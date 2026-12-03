package com.construction.dto.request.auth;

import com.construction.validation.annotation.NotBlankField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Login request")
public class LoginRequest {
    @Schema(description = "User Name")
    @NotBlankField(fieldName = "user.resource.username", message = "ATH_LOGIN_FAILED")
    private String username;

    @NotBlankField(fieldName = "user.resource.password", message = "ATH_LOGIN_FAILED")
    private String password;
}
