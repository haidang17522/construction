package com.construction.dao.model;

import lombok.*;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Getter
public class User implements Serializable {
    private Long id;
    private String fullName;
    private String username;
    private String email;
    private String phoneNumber;
    private String status;
    private Integer loginFailure;
    private String password;
    private LocalDateTime createdAt;
    private Long createdBy;
    private String createdByName;
    private LocalDateTime updatedAt;
    private Long updatedBy;
    private String updatedByName;
    private List<Role> roles;
    private List<OauthProvider> providers;
    private Boolean isSystemUser;
    private Boolean isLdap;
    private Long tokenVersion;
    private Long orgId;
    private String orgName;
    private String branchCode;
}
