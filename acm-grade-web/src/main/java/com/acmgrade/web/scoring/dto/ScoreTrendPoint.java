package com.acmgrade.web.scoring.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record ScoreTrendPoint(
        Instant calculatedAt,
        BigDecimal totalScore,
        String level,
        Integer rank) {
}
