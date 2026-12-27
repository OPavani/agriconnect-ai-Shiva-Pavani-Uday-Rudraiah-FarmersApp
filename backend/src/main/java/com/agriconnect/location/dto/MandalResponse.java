package com.agriconnect.location.dto;

import java.util.UUID;

public record MandalResponse(
        UUID id,
        UUID districtId,
        String code,
        String nameEn,
        String nameTe
) {
}
