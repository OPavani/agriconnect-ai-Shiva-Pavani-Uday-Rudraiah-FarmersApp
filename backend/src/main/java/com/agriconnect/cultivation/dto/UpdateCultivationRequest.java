package com.agriconnect.cultivation.dto;

import com.agriconnect.common.util.AreaUnit;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record UpdateCultivationRequest(
        UUID varietyId,
        UUID seasonId,
        Integer seasonYear,

        @DecimalMin(value = "0.01")
        BigDecimal cultivatedArea,

        AreaUnit areaUnit,
        LocalDate sowingDate,
        LocalDate expectedHarvestDate,
        LocalDate actualHarvestDate,

        @Size(max = 1000)
        String notes
) {
}
