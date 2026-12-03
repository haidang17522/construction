package com.construction.config.properties;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "app.security.jwt")
@Data
@Slf4j
public class JwtProperties {
    private String secret;
    private long expiration; //minutes
    private long refreshTokenExpiration;//minutes

}
