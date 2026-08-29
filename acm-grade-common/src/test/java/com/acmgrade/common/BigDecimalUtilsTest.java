package com.acmgrade.common;

import com.acmgrade.common.util.BigDecimalUtils;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BigDecimalUtilsTest {

    @Test
    void shouldClampWithinBounds() {
        BigDecimal result = BigDecimalUtils.clamp(BigDecimal.valueOf(120), BigDecimal.ZERO, BigDecimal.valueOf(100));
        assertEquals(BigDecimal.valueOf(100), result);
    }

    @Test
    void shouldCalculatePercentageWithStableScale() {
        BigDecimal result = BigDecimalUtils.percentage(BigDecimal.valueOf(3), BigDecimal.valueOf(4));
        assertEquals(new BigDecimal("75.000000"), result);
    }
}

