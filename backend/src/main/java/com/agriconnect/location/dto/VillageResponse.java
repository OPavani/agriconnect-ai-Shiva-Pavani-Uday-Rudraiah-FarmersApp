package com.agriconnect.location.dto;

import java.util.UUID;

public record VillageResponse(
        UUID id,
        UUID mandalId,
        String code,
        String nameEn,
        String nameTe,
        String pincode
) {
}
