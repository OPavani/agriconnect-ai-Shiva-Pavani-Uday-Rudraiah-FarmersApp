package com.agriconnect.cropstage.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.UUID;

public record RecordStageHistoryRequest(
        @NotNull(message = "Stage ID is required")
        UUID stageId,

        @NotNull(message = "Observed date is required")
        LocalDate observedDate,

        @Size(max = 1000)
        String notes
) {
}
