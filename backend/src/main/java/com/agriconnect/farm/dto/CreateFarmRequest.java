package com.agriconnect.farm.dto;

import com.agriconnect.common.util.AreaUnit;
import com.agriconnect.farm.entity.OwnershipType;
import com.agriconnect.location.dto.LocationRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record CreateFarmRequest(
        @NotBlank(message = "Farm name is required")
        @Size(min = 2, max = 150)
        String name,

        @NotNull(message = "Total area is required")
        @DecimalMin(value = "0.01", message = "Total area must be positive")
        BigDecimal totalArea,

        @NotNull(message = "Area unit is required")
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
