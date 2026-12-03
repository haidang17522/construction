package com.construction.config.properties;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Loads whitelist configurations from application.yml.
 * <p>
 * Example YAML: spring: security: whitelistToken: - "/swagger-ui" - "/v3/api-docs" whitelistApiKey:
 * - "/api/public" - "/health"
 */
@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "spring.security")
public class SecurityWhitelistProperties {

    /**
     * Endpoints that should bypass JWT token authentication.
     */
    private List<String> whitelistToken = new ArrayList<>();

    /**
     * Endpoints that should bypass API key authentication.
     */
    private List<String> whitelistApiKey = new ArrayList<>();

    private List<String> monitoringWhitelistIps = new ArrayList<>();

    private List<String> monitoringWhitelistEndpoints = new ArrayList<>();
}
