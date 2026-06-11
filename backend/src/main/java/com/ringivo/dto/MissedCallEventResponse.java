package com.ringivo.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

public record MissedCallEventResponse(
        UUID id,
        String eventType,
        OffsetDateTime eventAt,
        String payload
) {
}
