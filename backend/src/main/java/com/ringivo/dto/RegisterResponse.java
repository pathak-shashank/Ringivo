package com.ringivo.dto;

import java.util.UUID;

public record RegisterResponse(
    UUID clinicId,
    UUID userId,
    String clinicName,
    String accessToken,
    String refreshToken,
    long accessTokenExpiresIn,
    UserProfileResponse user
) {}
