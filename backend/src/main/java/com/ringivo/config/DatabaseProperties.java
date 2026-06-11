package com.ringivo.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "ringivo.database")
public record DatabaseProperties(
        String url,
        String username,
        String password,
        String driverClassName
) {
}
