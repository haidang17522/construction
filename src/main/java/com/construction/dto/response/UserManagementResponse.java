package com.construction.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.util.List;

@Schema(description = "User list information returned to client")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserManagementResponse {

    @Schema(description = "Hashed unique identifier of the user")
    private String idHashed;

    @Schema(description = "LDAP code or identifier for directory service integration")
    private String ldapCode;

    @Schema(description = "Unique username used for login")
    private String userName;

    @Schema(description = "Full name of the user")
    private String fullName;

    @Schema(description = "Code of the branch the user is assigned to")
    private String branchCode;

    @Schema(description = "Email address of the user")
    private String email;

    @Schema(description = "Contact phone number of the user")
    private String phoneNumber;

    @Schema(description = "Name of the branch the user is assigned to")
    private String branchName;

    @Schema(description = "Indicates whether the user account is synchronized or authenticated via LDAP (Y/N)")
    private String isldap;

    @Schema(description = "Encrypted password of the user")
    private String password;

    @Schema(description = "Job position or title of the user")
    private String position;

    @Schema(description = "Current status code of the user account")
    private String status;

    @Schema(description = "Display name of the current account status")
    private String statusName;

    @Schema(description = "Code of the department the user belongs to")
    private String department;

    @Schema(description = "Timestamp when the user record was created")
    private String createdDate;

    @Schema(description = "Timestamp when the user record was last updated")
    private String lastUpdated;

    @Schema(description = "Username or identifier of the person who created the record")
    private String createdBy;

    @Schema(description = "Identifier of the person who last updated the record")
    private Long updatedBy;

    @Schema(description = "Name of the person who last updated the record")
    private String updatedByName;

    @Schema(description = "List of detailed role objects assigned to the user")
    private List<RoleResponse> roles;

}
