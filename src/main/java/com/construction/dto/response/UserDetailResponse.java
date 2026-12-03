package com.construction.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "User details returned to the client")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserDetailResponse {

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

    @Schema(description = "Indicates whether the user account is synchronized or authenticated via LDAP")
    private String isldap;

    @Schema(description = "Job position or title of the user")
    private String position;

    @Schema(description = "Current status code of the user account")
    private String status;

    @Schema(description = "Display name of the current account status")
    private String statusName;

    @Schema(description = "Code of the department the user belongs to")
    private String department;

    @Schema(description = "Name of the department the user belongs to")
    private String departmentName;

    @Schema(description = "Timestamp when the user record was created")
    private LocalDateTime createdDate;

    @Schema(description = "Timestamp when the user record was last updated")
    private LocalDateTime lastUpdated;

    @Schema(description = "Username or identifier of the person who created the record")
    private String createdBy;

    @Schema(description = "Identifier of the person who last updated the record")
    private Long updatedBy;

    @Schema(description = "Name of the person who last updated the record")
    private String updatedByName;

    @Schema(description = "Indicates whether the current requester has permission to edit this user")
    private String isEdit;

    @Schema(description = "Indicates whether the current requester has permission to disable this user")
    private String isDisable;

    @Schema(description = "Indicates whether the current requester has permission to reset the password for this user")
    private String isResetPassword;

    @Schema(description = "Indicates whether the current requester has permission to restore this user account")
    private String isRestore;

    @Schema(description = "Indicates whether the current requester has permission to delete this user")
    private String isDelete;

    @Schema(description = "Customer Information File (CIF) number associated with the user, if applicable")
    private String cifNo;

    @Schema(description = "List of role codes assigned to the user")
    private List<String> listRoles;

    @Schema(description = "Detailed list of role objects assigned to the user")
    private List<RoleResponse> roles;
}
