package com.agriconnect.farmer.dto;

import com.agriconnect.location.dto.LocationResponse;

import java.time.Instant;
import java.util.UUID;

public record FarmerProfileResponse(
        UUID id,
        UUID userId,
        String farmerCode,
        String fullName,
        String phoneNumber,
        String preferredLanguage,
        Integer experienceYears,
        LocationResponse location,
        Instant createdAt,
        Instant updatedAt
) {
}
