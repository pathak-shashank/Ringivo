package com.ringivo.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "ringivo.email")
public record EmailProperties(
        boolean enabled,
        String host,
        int port,
        String username,
        String password,
        String from
) {
}
