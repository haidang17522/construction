package com.construction.dto.response.oauth;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "Thong tin OAuth provider")
public class OauthProviderResponse {

    @Schema(description = "Id")
    private Long oauthProviderId;

    @Schema(description = "Registration ID")
    private String registrationId;

    @Schema(description = "Client ID")
    private String clientId;

    @Schema(description = "Client Secret")
    private String clientSecret;

    @Schema(description = "Issuer URI")
    private String issuerUri;

    @Schema(description = "Authorization URI")
    private String authorizationUri;

    @Schema(description = "Token URI")
    private String tokenUri;

    @Schema(description = "User Info URI")
    private String userInfoUri;

    @Schema(description = "JWK Set URI")
    private String jwkSetUri;

    @Schema(description = "User Name Attribute")
    private String userNameAttribute;

    @Schema(description = "Scopes")
    private String scopes;

    @Schema(description = "Redirect URI")
    private String redirectUri;

    @Schema(description = "Enabled")
    private Boolean enabled;

    private String createdAt;
    private String updatedAt;
}
