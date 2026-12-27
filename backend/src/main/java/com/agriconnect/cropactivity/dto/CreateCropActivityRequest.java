package com.agriconnect.cropactivity.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CreateCropActivityRequest(
        @NotBlank(message = "Activity type is required")
        @Size(max = 50)
        String activityType,

        @NotNull(message = "Activity date is required")
        LocalDate activityDate,

        @NotBlank(message = "Description is required")
        @Size(max = 1000)
        String description,

        @DecimalMin(value = "0.00")
        BigDecimal costAmount
) {
}
