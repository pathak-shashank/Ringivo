package com.ringivo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SystemMessageRequest(
        @NotBlank @Size(max = 3000) String message
) {
}
