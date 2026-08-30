package com.acmgrade.web.scoring.dto;

import com.acmgrade.domain.shared.enums.MissingDataPolicy;
import com.acmgrade.domain.shared.enums.ScoringRuleStatus;
import java.time.Instant;

public record ScoringRuleVersionResponse(
        Long id,
        String version,
        String name,
        ScoringRuleStatus status,
        String weightsJson,
        String attendanceConfigJson,
        String nowcoderConfigJson,
        String codeforcesConfigJson,
        String levelsJson,
        MissingDataPolicy missingDataPolicy,
        Instant publishedAt,
        String createdBy,
        Instant createdAt) {
}
