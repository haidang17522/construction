package com.construction.dto.request.user;

import com.construction.validation.annotation.NotBlankField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Schema(description = "Reset Password User request")
public class ResetPasswordRequest {
    @NotBlankField(fieldName = "user.resource.password")
    private String password;

    @NotBlankField(fieldName = "user.resource.password")
    private String confirmPassword;
}
