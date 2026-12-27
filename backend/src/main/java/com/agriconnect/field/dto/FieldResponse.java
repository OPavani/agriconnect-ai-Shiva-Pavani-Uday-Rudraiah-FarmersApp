package com.agriconnect.field.dto;

import com.agriconnect.common.util.AreaUnit;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record FieldResponse(
        UUID id,
        UUID farmId,
        String farmName,
        String name,
        BigDecimal totalArea,
        BigDecimal usableArea,
        AreaUnit areaUnit,
        BigDecimal totalAreaAcres,
        BigDecimal usableAreaAcres,
        UUID soilTypeId,
        String soilTypeNameEn,
        String soilTypeNameTe,
        UUID irrigationTypeId,
        String irrigationTypeNameEn,
        String irrigationTypeNameTe,
        String surveySubdivision,
        String notes,
        Instant createdAt,
        Instant updatedAt
) {
}
