package com.agriconnect.location.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record LocationResponse(
        UUID id,
        UUID districtId,
        String districtNameEn,
        String districtNameTe,
        UUID mandalId,
        String mandalNameEn,
        String mandalNameTe,
        UUID villageId,
        String villageNameEn,
        String villageNameTe,
        String addressLine,
        String landmark,
        String pincode,
        BigDecimal latitude,
        BigDecimal longitude
) {
}
