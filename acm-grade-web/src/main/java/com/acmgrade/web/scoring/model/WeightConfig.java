package com.acmgrade.web.scoring.model;

import java.math.BigDecimal;

public record WeightConfig(
        BigDecimal attendanceWeight,
        BigDecimal nowcoderWeight,
        BigDecimal codeforcesWeight) {
}
