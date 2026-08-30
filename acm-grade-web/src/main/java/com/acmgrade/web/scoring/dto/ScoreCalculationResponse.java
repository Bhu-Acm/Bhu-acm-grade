package com.acmgrade.web.scoring.dto;

import java.util.List;

public record ScoreCalculationResponse(
        Long periodId,
        Long ruleVersionId,
        int calculatedCount,
        List<ScoreSnapshotResponse> snapshots) {
}
