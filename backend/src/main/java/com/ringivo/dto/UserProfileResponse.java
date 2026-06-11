package com.ringivo.dto;

import com.ringivo.entity.Role;

import java.util.UUID;

public record UserProfileResponse(
        UUID id,
        UUID clinicId,
        String clinicName,
        String name,
        String email,
        Role role
) {
}
