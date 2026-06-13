package com.ringivo.dto;

import java.time.Instant;

public record PatientTimelineItemResponse(
        String type,
        String title,
        String description,
        Instant occurredAt
) {
}
