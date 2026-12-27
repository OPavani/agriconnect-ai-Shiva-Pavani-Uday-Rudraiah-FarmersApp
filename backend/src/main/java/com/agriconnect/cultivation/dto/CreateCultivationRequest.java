package com.agriconnect.cultivation.dto;

import com.agriconnect.common.util.AreaUnit;
import com.agriconnect.cultivation.entity.CultivationStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record CreateCultivationRequest(
        @NotNull(message = "Crop is required")
        UUID cropId,

        UUID varietyId,
        UUID seasonId,
        Integer seasonYear,
        UUID currentStageId,

        @NotNull(message = "Cultivated area is required")
        @DecimalMin(value = "0.01", message = "Cultivated area must be positive")
        BigDecimal cultivatedArea,

        @NotNull(message = "Area unit is required")
        AreaUnit areaUnit,

        @NotNull(message = "Sowing date is required")
        LocalDate sowingDate,

        LocalDate expectedHarvestDate,
        CultivationStatus status,

        @Size(max = 1000)
        String notes
) {
}
