package com.agriconnect.crop.dto;

import java.util.UUID;

public record CropVarietyResponse(
        UUID id,
        UUID cropId,
        String code,
        String nameEn,
        String nameTe,
        Integer durationDays,
        boolean sampleData
) {
}
