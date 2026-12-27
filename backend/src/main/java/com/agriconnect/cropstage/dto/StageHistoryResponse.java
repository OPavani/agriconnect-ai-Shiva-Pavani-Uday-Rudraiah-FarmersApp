package com.agriconnect.cropstage.dto;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record StageHistoryResponse(
        UUID id,
        UUID fieldCropId,
        UUID stageId,
        String stageNameEn,
        String stageNameTe,
        LocalDate observedDate,
        String notes,
        Instant createdAt
) {
}
