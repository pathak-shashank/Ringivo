package com.ringivo.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
    // Clinic info
    @NotBlank(message = "Clinic name is required")
    @Size(max = 160, message = "Clinic name must be at most 160 characters")
    String clinicName,

    @NotBlank(message = "Address is required")
    @Size(max = 500, message = "Address must be at most 500 characters")
    String address,

    @NotBlank(message = "Timezone is required")
    @Size(max = 80, message = "Timezone must be at most 80 characters")
    String timezone,

    @NotBlank(message = "Phone is required")
    @Size(max = 30, message = "Phone must be at most 30 characters")
    String phone,

    @NotBlank(message = "WhatsApp number is required")
    @Size(max = 30, message = "WhatsApp number must be at most 30 characters")
    String whatsappNumber,

    // Admin info
    @NotBlank(message = "Owner name is required")
    @Size(max = 140, message = "Owner name must be at most 140 characters")
    String ownerName,

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    @Size(max = 180, message = "Email must be at most 180 characters")
    String email,

    @NotBlank(message = "Password is required")
    @Size(min = 8, max = 100, message = "Password must be between 8 and 100 characters")
    String password,

    // Optional
    String specialization,
    Integer numberOfDoctors
) {}


