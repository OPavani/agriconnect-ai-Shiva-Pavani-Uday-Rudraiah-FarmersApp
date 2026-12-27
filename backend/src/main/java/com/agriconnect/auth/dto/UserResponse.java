package com.agriconnect.auth.dto;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

public record UserResponse(
        UUID id,
        String phoneNumber,
        String fullName,
        String email,
        String preferredLanguage,
        boolean phoneVerified,
        Set<String> roles,
        boolean farmerProfileCompleted,
        Instant lastLoginAt
) {
}
