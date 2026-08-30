package com.acmgrade.web.scoring.model;

import java.math.BigDecimal;

public record DifficultyBandConfig(
        String label,
        Integer minRating,
        Integer maxRating,
        BigDecimal coefficient) {
}
