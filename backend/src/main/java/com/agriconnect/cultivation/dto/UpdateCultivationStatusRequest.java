package com.agriconnect.cultivation.dto;

import com.agriconnect.cultivation.entity.CultivationStatus;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record UpdateCultivationStatusRequest(
        @NotNull(message = "Status is required")
        CultivationStatus status,
        LocalDate actualHarvestDate,
        String notes
) {
}
