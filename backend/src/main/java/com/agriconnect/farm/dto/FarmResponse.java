package com.agriconnect.farm.dto;

import com.agriconnect.common.util.AreaUnit;
import com.agriconnect.farm.entity.OwnershipType;
import com.agriconnect.location.dto.LocationResponse;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record FarmResponse(
        UUID id,
        UUID farmerId,
        String name,
        BigDecimal totalArea,
        AreaUnit areaUnit,
        BigDecimal totalAreaAcres,
        String surveyNumber,
        OwnershipType ownershipType,
        String notes,
        LocationResponse location,
        Instant createdAt,
        Instant updatedAt
) {
}
