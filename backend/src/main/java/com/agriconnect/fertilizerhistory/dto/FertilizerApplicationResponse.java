package com.agriconnect.fertilizerhistory.dto;

import com.agriconnect.fertilizerhistory.entity.QuantityUnit;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record FertilizerApplicationResponse(
        UUID id,
        UUID fieldCropId,
        String fertilizerName,
        String brandName,
        BigDecimal quantity,
        QuantityUnit quantityUnit,
        String applicationMethod,
        LocalDate applicationDate,
        String notes,
        Instant createdAt
) {
}
