package com.ringivo.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

public record DoctorAwayTimeResponse(
    UUID id,
    OffsetDateTime startAt,
    OffsetDateTime endAt,
    String reason
) {}
