package com.ringivo.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

@ConfigurationProperties(prefix = "ringivo.messages")
public record MessageProperties(
        String missedCallText,
        List<String> missedCallButtons,
        String reminderTemplate,
        String reviewRequestText
) {
}
