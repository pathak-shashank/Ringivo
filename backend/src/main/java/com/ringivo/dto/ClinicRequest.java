package com.ringivo.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ClinicRequest(
        @NotBlank @Size(max = 160) String name,
        @NotBlank @Size(max = 30) String phone,
        @NotBlank @Size(max = 30) String whatsappNumber,
        @NotBlank @Email @Size(max = 180) String email,
        @NotBlank @Size(max = 500) String address,
        @NotBlank @Size(max = 80) String timezone,
        @Size(max = 140) String ownerName,
        @Size(max = 100) String specialization,
        Integer numberOfDoctors,
        boolean active
) {
}
