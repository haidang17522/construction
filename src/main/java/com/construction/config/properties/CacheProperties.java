package com.construction.config.properties;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;


@Setter
@Getter
@NoArgsConstructor
@ConfigurationProperties(prefix = "cache")
@Component
public class CacheProperties {
    private Map<String, Long> ttl = new HashMap<>();
}
