package com.construction.config;

import com.cloudinary.Cloudinary;
import com.construction.config.properties.CloudinaryProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class CloudinaryConfig {

    private final CloudinaryProperties properties;

    @Bean
    public Cloudinary cloudinary() {
        Map<String, Object> config = new HashMap<>();
        config.put("cloud_name", properties.getCloudName());
        config.put("api_key", properties.getApiKey());
        config.put("api_secret", properties.getApiSecret());
        if (StringUtils.isNotBlank(properties.getFolder())) {
            config.put("folder", properties.getFolder());
        }
        log.info("Cloudinary configured for cloud_name={}", properties.getCloudName());
        return new Cloudinary(config);
    }
}
