package com.construction.dto.response;

import com.construction.dto.response.oauth.UserOauthProviderResponse;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {
    private String idHashed;
    private String username;
    private String fullName;
    private String status;
    private String email;
    private String phoneNumber;
    private Long tokenVersion;
    private Boolean isLdap;
    private LocalDateTime createdAt;
    private String createdByName;
    private LocalDateTime updatedAt;
    private String updatedByName;
    private List<RoleResponse> roles;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private List<UserOauthProviderResponse> providers;

    private Long orgId;
    private String orgName;
}
