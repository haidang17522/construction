package com.construction.config.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@ConfigurationProperties(prefix = "app.security.keys")
@Data
@Component
public class PasswordKeyProperties {
    private String privateKey;
    private String publicKey;
}
