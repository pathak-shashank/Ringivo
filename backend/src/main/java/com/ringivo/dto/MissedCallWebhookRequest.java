package com.ringivo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.OffsetDateTime;
import java.util.UUID;

public record MissedCallWebhookRequest(
        @NotNull UUID clinicId,
        @NotBlank @Size(max = 30) String patientMobile,
        @Size(max = 140) String patientName,
        @NotBlank @Size(max = 120) String callSid,
        OffsetDateTime receivedAt,
        String payload
) {
}
