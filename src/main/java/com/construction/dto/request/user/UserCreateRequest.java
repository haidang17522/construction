package com.construction.dto.request.user;

import com.construction.constant.AppConstants;
import com.construction.validation.annotation.ListSizeField;
import com.construction.validation.annotation.NotBlankField;
import com.construction.validation.annotation.PatternField;
import com.construction.validation.annotation.SizeField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "User creation request")
public class UserCreateRequest {

    @Schema(description = "User Name")
    @NotBlankField(fieldName = "user.resource.username")
    private String username;

    @SizeField(max = 255, fieldName = "user.resource.fullname")
    @Schema(description = "Full name", example = "John Doe")
    private String fullName;

    @NotBlankField(fieldName = "user.resource.email")
    @PatternField(
            regex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$",
            fieldName = "user.resource.email"
    )
    @SizeField(max = 100, fieldName = "user.resource.email")
    @Schema(description = "Email", example = "jdoe@example.com")
    private String email;

    @SizeField(max = 20, fieldName = "user.resource.mobile")
    @PatternField(regex = AppConstants.REGEX_MOBILE_VALID, fieldName = "user.resource.mobile")
    @Schema(description = "Phone number", example = "+84901234567")
    private String phoneNumber;

    @Schema(description = "Password")
    private String password;

    @Schema(description = "Confirm Password")
    private String confirmPassword;

    @Schema(description = "Role code list ")
    @NotBlankField(fieldName = "role.resource.code")
    @ListSizeField(fieldName = "role.resource.code", min = 1)
    private List<String> roles;

    @Schema(description = "Provider list ")
    private List<CreateUserProviderRequest> providers;

    @Schema(description = "Organization ID (reference to BranchInformation)")
    @NotBlankField(fieldName = "user.resource.orgId")
    private Long orgId;

}
