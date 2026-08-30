package com.acmgrade.web.scoring.model;

import java.math.BigDecimal;

public record AttendanceScoreConfig(
        BigDecimal lateDeduction,
        BigDecimal absentDeduction,
        BigDecimal zeroRequiredScore) {
}
