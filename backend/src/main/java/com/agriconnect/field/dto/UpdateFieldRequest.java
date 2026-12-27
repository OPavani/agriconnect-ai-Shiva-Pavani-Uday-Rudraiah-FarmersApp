package com.agriconnect.field.dto;

import com.agriconnect.common.util.AreaUnit;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.UUID;

public record UpdateFieldRequest(
        @Size(min = 2, max = 150)
        String name,

        @DecimalMin(value = "0.01")
        BigDecimal totalArea,

        @DecimalMin(value = "0.01")
        BigDecimal usableArea,

        AreaUnit areaUnit,
        UUID soilTypeId,
        UUID irrigationTypeId,

        @Size(max = 80)
        String surveySubdivision,

        @Size(max = 1000)
        String notes
) {
}
