package com.ringivo.dto;

import com.ringivo.entity.WhatsappConnectionStatus;
import jakarta.validation.constraints.Size;

public record ClinicWhatsappSettingsRequest(
        @Size(max = 30) String phoneNumber,
        @Size(max = 120) String phoneNumberId,
        @Size(max = 120) String businessAccountId,
        @Size(max = 5000) String accessToken,
        WhatsappConnectionStatus status,
        Boolean enabled
) {
}
