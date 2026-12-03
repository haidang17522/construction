package com.construction.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Response payload containing basic user information after successful login")
public class UserLoginResponse {

    @Schema(description = "Unique identifier of the user")
    private Long id;

    @Schema(description = "Unique username used for login")
    private String username;

    @Schema(description = "Indicates whether the user account is synchronized or authenticated via LDAP")
    private String isldap;

    @Schema(description = "LDAP code or identifier for directory service integration")
    private String ldapCode;

    @Schema(description = "Full name of the user")
    private String fullName;

    @Schema(description = "Code of the branch the user is assigned to")
    private String branchCode;

    @Schema(description = "Name of the branch the user is assigned to")
    private String branchName;

    @Schema(description = "List of roles assigned to the user for permission evaluation")
    private List<RoleResponse> roles;

    @Schema(description = "Current status of the user account")
    private String status;

    public UserLoginResponse(Long userId, String username) {
        this.id = userId;
        this.username = username;
    }
}
