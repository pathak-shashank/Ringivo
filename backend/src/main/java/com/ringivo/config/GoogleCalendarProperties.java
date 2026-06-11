package com.ringivo.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "ringivo.google-calendar")
public record GoogleCalendarProperties(
        boolean enabled,
        String baseUrl,
        String calendarId,
        String accessToken,
        String reviewLink
) {
}
