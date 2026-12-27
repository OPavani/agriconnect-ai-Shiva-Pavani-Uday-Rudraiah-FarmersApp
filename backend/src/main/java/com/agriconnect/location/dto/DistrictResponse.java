package com.agriconnect.location.dto;

import java.util.UUID;

public record DistrictResponse(
        UUID id,
        String code,
        String nameEn,
        String nameTe
) {
}
