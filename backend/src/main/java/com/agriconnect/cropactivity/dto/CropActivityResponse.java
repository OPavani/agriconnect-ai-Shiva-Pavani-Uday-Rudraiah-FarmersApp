package com.agriconnect.cropactivity.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record CropActivityResponse(
        UUID id,
        UUID fieldCropId,
        String activityType,
        LocalDate activityDate,
        String description,
        BigDecimal costAmount,
        Instant createdAt
) {
}
