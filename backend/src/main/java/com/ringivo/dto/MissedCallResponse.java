package com.ringivo.dto;

import com.ringivo.entity.MissedCallStatus;

import java.time.OffsetDateTime;
import java.util.UUID;

public record MissedCallResponse(
        UUID id,
        String patientMobile,
        String patientName,
        String callSid,
        OffsetDateTime receivedAt,
        MissedCallStatus status,
        boolean recovered,
        OffsetDateTime whatsappTriggeredAt
) {
}
