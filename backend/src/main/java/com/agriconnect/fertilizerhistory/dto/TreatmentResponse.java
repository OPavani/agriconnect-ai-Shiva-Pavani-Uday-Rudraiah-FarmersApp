package com.agriconnect.fertilizerhistory.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record TreatmentResponse(
        UUID id,
        UUID fieldCropId,
        String treatmentType,
        String productName,
        String targetIssue,
        BigDecimal quantity,
        String quantityUnit,
        String applicationMethod,
        LocalDate treatmentDate,
        String outcomeNotes,
        Instant createdAt
) {
}
