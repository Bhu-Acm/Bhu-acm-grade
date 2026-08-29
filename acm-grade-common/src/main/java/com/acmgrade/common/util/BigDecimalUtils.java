package com.acmgrade.common.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class BigDecimalUtils {

    public static final BigDecimal ZERO = BigDecimal.ZERO;
    public static final BigDecimal ONE = BigDecimal.ONE;
    public static final BigDecimal ONE_HUNDRED = BigDecimal.valueOf(100L);
    public static final int DEFAULT_SCALE = 2;

    private BigDecimalUtils() {
    }

    public static BigDecimal percentage(BigDecimal numerator, BigDecimal denominator) {
        if (denominator == null || denominator.compareTo(ZERO) == 0) {
            return ZERO;
        }
        return numerator.multiply(ONE_HUNDRED).divide(denominator, 6, RoundingMode.HALF_UP);
    }

    public static BigDecimal clamp(BigDecimal value, BigDecimal min, BigDecimal max) {
        BigDecimal actual = value == null ? ZERO : value;
        if (actual.compareTo(min) < 0) {
            return min;
        }
        if (actual.compareTo(max) > 0) {
            return max;
        }
        return actual;
    }

    public static BigDecimal scale(BigDecimal value) {
        return (value == null ? ZERO : value).setScale(DEFAULT_SCALE, RoundingMode.HALF_UP);
    }
}

