package com.agriconnect.field.dto;

import com.agriconnect.common.util.AreaUnit;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.UUID;

public record CreateFieldRequest(
        @NotBlank(message = "Field name is required")
        @Size(min = 2, max = 150)
        String name,

        @NotNull(message = "Total area is required")
        @DecimalMin(value = "0.01", message = "Total area must be positive")
        BigDecimal totalArea,

        @NotNull(message = "Usable area is required")
        @DecimalMin(value = "0.01", message = "Usable area must be positive")
        BigDecimal usableArea,

        @NotNull(message = "Area unit is required")
        AreaUnit areaUnit,

        UUID soilTypeId,
        UUID irrigationTypeId,

        @Size(max = 80)
        String surveySubdivision,

        @Size(max = 1000)
        String notes
) {
}
