package com.ringivo.integration;

public record ProviderMessageResponse(
        String provider,
        String providerMessageId,
        String status
) {
}
