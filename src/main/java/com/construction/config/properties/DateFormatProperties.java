package com.construction.config.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@ConfigurationProperties(prefix = "app.format")
@Data
@Component
public class DateFormatProperties {
    private String formatDateTime = "yyyy-MM-dd HH:mm:ss";
    private String formatDate = "dd/MM/yyyy";
}
