package com.agriconnect.common.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Converts Indian agricultural land area units to normalized acres for exact validation.
 * 1 Acre = 100 Cents = 40 Guntas ≈ 0.40468564 Hectares (1 Hectare ≈ 2.47105381 Acres).
 */
public final class AreaUnitConverter {

    private static final BigDecimal HECTARE_TO_ACRE = new BigDecimal("2.47105381");
    private static final BigDecimal CENT_TO_ACRE = new BigDecimal("0.0100");
    private static final BigDecimal GUNTA_TO_ACRE = new BigDecimal("0.0250");

    private AreaUnitConverter() {
    }

    public static BigDecimal toAcres(BigDecimal value, AreaUnit unit) {
        if (value == null || unit == null) {
            throw new IllegalArgumentException("Area value and unit are required");
        }
        return switch (unit) {
            case ACRE -> value.setScale(4, RoundingMode.HALF_UP);
            case HECTARE -> value.multiply(HECTARE_TO_ACRE).setScale(4, RoundingMode.HALF_UP);
            case CENT -> value.multiply(CENT_TO_ACRE).setScale(4, RoundingMode.HALF_UP);
            case GUNTA -> value.multiply(GUNTA_TO_ACRE).setScale(4, RoundingMode.HALF_UP);
        };
    }

    public static BigDecimal fromAcres(BigDecimal acres, AreaUnit targetUnit) {
        if (acres == null || targetUnit == null) {
            throw new IllegalArgumentException("Acres value and target unit are required");
        }
        return switch (targetUnit) {
            case ACRE -> acres.setScale(4, RoundingMode.HALF_UP);
            case HECTARE -> acres.divide(HECTARE_TO_ACRE, 4, RoundingMode.HALF_UP);
            case CENT -> acres.divide(CENT_TO_ACRE, 4, RoundingMode.HALF_UP);
            case GUNTA -> acres.divide(GUNTA_TO_ACRE, 4, RoundingMode.HALF_UP);
        };
    }
}
