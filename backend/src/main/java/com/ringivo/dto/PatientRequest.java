package com.ringivo.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PatientRequest(
        @NotBlank @Size(max = 140) String name,
        @NotBlank @Size(max = 30) String mobile,
        @Email @Size(max = 180) String email,
        @Size(max = 2000) String notes
) {
}
