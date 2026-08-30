package com.acmgrade.web.scoring.dto;

import com.acmgrade.domain.shared.enums.ScoreSnapshotStatus;
import java.math.BigDecimal;
import java.time.Instant;

public record ScoreSnapshotResponse(
        Long id,
        Long periodId,
        Long studentId,
        Long ruleVersionId,
        BigDecimal attendanceScore,
        BigDecimal nowcoderScore,
        BigDecimal codeforcesScore,
        BigDecimal totalScore,
        String level,
        Integer rank,
        ScoreSnapshotStatus status,
        String details,
        Instant calculatedAt) {
}
