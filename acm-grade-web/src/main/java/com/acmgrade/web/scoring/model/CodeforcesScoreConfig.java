package com.acmgrade.web.scoring.model;

import java.math.BigDecimal;
import java.util.List;

public record CodeforcesScoreConfig(
        Integer targetProblems,
        BigDecimal quantityWeight,
        BigDecimal difficultyWeight,
        List<DifficultyBandConfig> difficultyBands) {
}
