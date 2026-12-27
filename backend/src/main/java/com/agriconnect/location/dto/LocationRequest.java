package com.agriconnect.location.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.UUID;

public record LocationRequest(
        UUID districtId,
        UUID mandalId,
        UUID villageId,

        @Size(max = 500)
        String addressLine,

        @Size(max = 200)
        String landmark,

        @Pattern(regexp = "^(\\d{6})?$", message = "Pincode must be 6 digits")
        String pincode,

        @DecimalMin(value = "-90.0") @DecimalMax(value = "90.0")
        BigDecimal latitude,

        @DecimalMin(value = "-180.0") @DecimalMax(value = "180.0")
        BigDecimal longitude
) {
}
