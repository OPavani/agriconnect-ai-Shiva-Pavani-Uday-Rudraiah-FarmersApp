package com.agriconnect.fertilizerhistory.dto;

import com.agriconnect.fertilizerhistory.entity.QuantityUnit;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CreateFertilizerApplicationRequest(
        @NotBlank(message = "Fertilizer name is required")
        @Size(max = 160)
        String fertilizerName,

        @Size(max = 160)
        String brandName,

        @NotNull(message = "Quantity is required")
        @DecimalMin(value = "0.001", message = "Quantity must be positive")
        BigDecimal quantity,

        @NotNull(message = "Quantity unit is required")
        QuantityUnit quantityUnit,

        @Size(max = 60)
        String applicationMethod,

        @NotNull(message = "Application date is required")
        LocalDate applicationDate,

        @Size(max = 1000)
        String notes
) {
}
