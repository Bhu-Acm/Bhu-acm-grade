package com.acmgrade.web.nowcoder.dto;

import com.acmgrade.domain.shared.enums.PlatformDataSourceType;
import java.time.Instant;

public record NowcoderScoreResponse(
        Long id,
        Long contestId,
        Long studentId,
        Integer rank,
        Integer solvedCount,
        PlatformDataSourceType source,
        Boolean manualOverride,
        String rawData,
        String overrideReason,
        String updatedBy,
        String remark,
        Instant createdAt,
        Instant updatedAt) {
}
