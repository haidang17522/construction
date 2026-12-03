package com.construction.config.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@ConfigurationProperties(prefix = "app.security.signature.keys")
@Data
@Component
public class SignatureKeyProperties {
    private String privateKey;
    private String publicKey;
}
