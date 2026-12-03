package com.construction.dto.response.oauth;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Schema(description = "Thong tin OAuth provider")
public class UserOauthProviderResponse {
    private Long providerId;
    @Schema(description = "Id")
    private String registrationId;

    private String providerIdRef;

    @Schema(description = "Enabled")
    private Boolean enabled;
}
