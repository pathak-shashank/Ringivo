package com.ringivo.dto;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record AssignConversationRequest(
        @NotNull(message = "User ID is required")
        UUID userId
) {
}
