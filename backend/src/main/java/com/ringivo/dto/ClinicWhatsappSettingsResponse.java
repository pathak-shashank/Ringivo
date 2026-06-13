package com.ringivo.dto;

import com.ringivo.entity.WhatsappConnectionStatus;

import java.time.Instant;
import java.util.UUID;

public record ClinicWhatsappSettingsResponse(
        UUID id,
        UUID clinicId,
        String phoneNumber,
        String phoneNumberId,
        String businessAccountId,
        boolean accessTokenConfigured,
        WhatsappConnectionStatus status,
        boolean enabled,
        boolean usingGlobalFallback,
        Instant updatedAt
) {
}
