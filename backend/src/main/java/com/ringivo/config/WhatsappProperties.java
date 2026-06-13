package com.ringivo.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "ringivo.whatsapp")
public record WhatsappProperties(
        boolean enabled,
        String baseUrl,
        String phoneNumberId,
        String accessToken,
        String templateNamespace,
        String missedCallTemplate,
        String webhookVerifyToken
) {
}
