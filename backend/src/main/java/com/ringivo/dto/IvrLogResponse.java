package com.ringivo.dto;

import com.ringivo.entity.IvrAction;

import java.time.OffsetDateTime;
import java.util.UUID;

public record IvrLogResponse(
        UUID id,
        String callerNumber,
        String callSid,
        String selection,
        IvrAction action,
        OffsetDateTime selectedAt
) {
}
