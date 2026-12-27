package com.agriconnect.crop.dto;

import java.util.UUID;

public record CropResponse(
        UUID id,
        String code,
        String nameEn,
        String nameTe,
        String scientificName,
        String category,
        Integer typicalDurationDays
) {
}
