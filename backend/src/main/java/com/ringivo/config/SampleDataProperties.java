package com.ringivo.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "ringivo.sample-data")
public record SampleDataProperties(
        boolean enabled,
        String clinicName,
        String adminEmail,
        String adminPassword,
        String superAdminEmail,
        String superAdminPassword
) {
}
