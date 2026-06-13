package com.ringivo.dto;

import jakarta.validation.constraints.NotBlank;

public record SendMessageRequest(
        @NotBlank(message = "Message cannot be blank")
        String message
) {
}
