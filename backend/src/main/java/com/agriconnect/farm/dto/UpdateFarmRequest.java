package com.agriconnect.farm.dto;

import com.agriconnect.common.util.AreaUnit;
import com.agriconnect.farm.entity.OwnershipType;
import com.agriconnect.location.dto.LocationRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record UpdateFarmRequest(
        @Size(min = 2, max = 150)
        String name,

        @DecimalMin(value = "0.01")
        BigDecimal totalArea,

        AreaUnit areaUnit,

        @Size(max = 80)
        String surveyNumber,

        OwnershipType ownershipType,

        @Size(max = 1000)
        String notes,

        @Valid
        LocationRequest location
) {
}
