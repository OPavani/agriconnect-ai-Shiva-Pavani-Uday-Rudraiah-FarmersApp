package com.agriconnect.fertilizerhistory.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CreateTreatmentRequest(
        @NotBlank(message = "Treatment type is required")
        @Size(max = 60)
        String treatmentType,

        @NotBlank(message = "Product name is required")
        @Size(max = 160)
        String productName,

        @Size(max = 200)
        String targetIssue,

        @DecimalMin(value = "0.001")
        BigDecimal quantity,

        @Size(max = 30)
        String quantityUnit,

        @Size(max = 60)
        String applicationMethod,

        @NotNull(message = "Treatment date is required")
        LocalDate treatmentDate,

        @Size(max = 1000)
        String outcomeNotes
) {
}
