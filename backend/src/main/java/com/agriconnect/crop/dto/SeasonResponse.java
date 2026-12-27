package com.agriconnect.crop.dto;

import java.util.UUID;

public record SeasonResponse(
        UUID id,
        String code,
        String nameEn,
        String nameTe,
        Integer startMonth,
        Integer endMonth
) {
}
