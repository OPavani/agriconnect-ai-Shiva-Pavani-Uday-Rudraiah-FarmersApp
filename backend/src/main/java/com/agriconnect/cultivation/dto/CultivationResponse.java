package com.agriconnect.cultivation.dto;

import com.agriconnect.common.util.AreaUnit;
import com.agriconnect.cultivation.entity.CultivationStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record CultivationResponse(
        UUID fieldCropId,
        UUID fieldId,
        String fieldName,
        UUID farmId,
        String farmName,
        UUID cropId,
        String cropNameEn,
        String cropNameTe,
        UUID varietyId,
        String varietyNameEn,
        String varietyNameTe,
        UUID seasonId,
        String seasonNameEn,
        String seasonNameTe,
        Integer seasonYear,
        UUID currentStageId,
        String currentStageNameEn,
        String currentStageNameTe,
        BigDecimal cultivatedArea,
        AreaUnit areaUnit,
        BigDecimal cultivatedAreaAcres,
        LocalDate sowingDate,
        LocalDate expectedHarvestDate,
        LocalDate actualHarvestDate,
        CultivationStatus status,
        String notes,
        Instant createdAt,
        Instant updatedAt
) {
}
