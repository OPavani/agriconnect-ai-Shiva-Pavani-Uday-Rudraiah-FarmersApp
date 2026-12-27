package com.agriconnect.cropstage.dto;

import java.util.UUID;

public record CropStageResponse(
        UUID id,
        UUID cropId,
        String code,
        String nameEn,
        String nameTe,
        int sequenceOrder,
        Integer typicalDayFrom,
        Integer typicalDayTo
) {
}
