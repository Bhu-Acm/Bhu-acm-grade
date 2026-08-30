package com.acmgrade.web.codeforces.dto;

import com.acmgrade.domain.shared.enums.PlatformDataSourceType;
import java.time.Instant;

public record CodeforcesRecordResponse(
        Long id,
        Long periodId,
        Long studentId,
        Integer totalSolved,
        String difficultyStats,
        Integer rating,
        Integer maxRating,
        Integer contestCount,
        PlatformDataSourceType source,
        Boolean manualOverride,
        String overrideReason,
        String updatedBy,
        String rawData,
        Instant createdAt,
        Instant updatedAt) {
}
