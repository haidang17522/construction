package com.construction.config.security;

import com.construction.config.properties.CorsConfigProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Slf4j
@Configuration
public class CorsConfig {

    /**
     * Configures the CORS source based on the provided configuration properties.
     *
     * @param corsProperties Object containing the list of mappings and security policies.
     * @return A configured {@link CorsConfigurationSource} for the application.
     */
    @Bean
    @Primary
    public CorsConfigurationSource corsConfigurationSource(CorsConfigProperties corsProperties) {
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();

        for (CorsConfigProperties.CorsMapping mapping : corsProperties.getMappings()) {
            log.info(">>> Configuring CORS for path: {}, allowedOrigins: {}, allowedMethods: {}, allowedHeaders: {}, allowCredentials: {}",
                    mapping.getPath(), mapping.getAllowedOrigins(), mapping.getAllowedMethods(), mapping.getAllowedHeaders(), mapping.isAllowedCredential());
            CorsConfiguration config = new CorsConfiguration();

            // Handle allowed origins
            if (mapping.getAllowedOrigins() == null || mapping.getAllowedOrigins().contains("*")) {
                config.addAllowedOriginPattern("*");
            } else {
                mapping.getAllowedOrigins().forEach(config::addAllowedOriginPattern);
            }

            // Handle allowed methods
            if (mapping.getAllowedMethods() == null || mapping.getAllowedMethods().contains("*")) {
                config.addAllowedMethod("*");
            } else {
                mapping.getAllowedMethods().forEach(config::addAllowedMethod);
            }

            // Handle allowed headers
            if (mapping.getAllowedHeaders() == null || mapping.getAllowedHeaders().contains("*")) {
                config.addAllowedHeader("*");
            } else {
                mapping.getAllowedHeaders().forEach(config::addAllowedHeader);
            }

            if (mapping.getExposedHeaders() == null || mapping.getExposedHeaders().contains("*")) {
                config.addExposedHeader("*");
            } else {
                mapping.getExposedHeaders().forEach(config::addExposedHeader);
            }
            config.setAllowCredentials(mapping.isAllowedCredential());

            // Register mapping
            source.registerCorsConfiguration(mapping.getPath(), config);
        }

        return source;
    }
}
