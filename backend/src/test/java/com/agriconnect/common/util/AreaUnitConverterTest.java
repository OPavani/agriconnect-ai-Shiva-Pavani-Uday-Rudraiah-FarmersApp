package com.agriconnect.common.util;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AreaUnitConverterTest {

    @Test
    void convertsAcresUnchangedWithScale4() {
        assertEquals(new BigDecimal("2.5000"), AreaUnitConverter.toAcres(new BigDecimal("2.5"), AreaUnit.ACRE));
    }

    @Test
    void convertsCentsAndGuntasToAcres() {
        assertEquals(new BigDecimal("1.0000"), AreaUnitConverter.toAcres(new BigDecimal("100"), AreaUnit.CENT));
        assertEquals(new BigDecimal("1.0000"), AreaUnitConverter.toAcres(new BigDecimal("40"), AreaUnit.GUNTA));
    }

    @Test
    void convertsHectaresToAcres() {
        assertEquals(new BigDecimal("2.4711"), AreaUnitConverter.toAcres(new BigDecimal("1"), AreaUnit.HECTARE));
    }
}
