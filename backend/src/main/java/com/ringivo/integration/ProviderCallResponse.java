package com.ringivo.integration;

public record ProviderCallResponse(
        String provider,
        String providerCallId,
        String status
) {
}
