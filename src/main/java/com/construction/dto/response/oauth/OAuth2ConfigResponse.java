package com.construction.dto.response.oauth;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class OAuth2ConfigResponse {
    private String registrationId;
    private String scopes;
    private String url;
}
