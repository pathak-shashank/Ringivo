package com.ringivo.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "ringivo.exotel")
public record ExotelProperties(
        boolean enabled,
        String baseUrl,
        String accountSid,
        String apiKey,
        String apiToken,
        String callerId
) {
}
