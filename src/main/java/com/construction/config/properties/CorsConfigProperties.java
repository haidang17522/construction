package com.construction.config.properties;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Setter
@Getter
@NoArgsConstructor
@ConfigurationProperties(prefix = "app.cors")
@Component
public class CorsConfigProperties {

    private List<CorsMapping> mappings = new ArrayList<>();

    @Setter
    @Getter
    public static class CorsMapping {
        private String path;
        private boolean allowedCredential = false;
        private List<String> allowedOrigins = new ArrayList<>();
        private List<String> allowedMethods = new ArrayList<>();
        private List<String> allowedHeaders = List.of("*");
        private List<String> exposedHeaders = new ArrayList<>();
    }
}
