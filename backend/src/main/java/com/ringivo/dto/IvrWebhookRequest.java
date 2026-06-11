package com.ringivo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.OffsetDateTime;
import java.util.UUID;

public record IvrWebhookRequest(
        @NotNull UUID clinicId,
        @NotBlank @Size(max = 30) String callerNumber,
        @NotBlank @Size(max = 120) String callSid,
        @NotBlank @Size(max = 10) String selection,
        OffsetDateTime selectedAt
) {
}
