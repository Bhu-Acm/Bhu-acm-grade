package com.acmgrade.web.scoring.model;

import java.math.BigDecimal;

public record LevelBandConfig(
        String level,
        BigDecimal minScore,
        BigDecimal maxScore) {
}
