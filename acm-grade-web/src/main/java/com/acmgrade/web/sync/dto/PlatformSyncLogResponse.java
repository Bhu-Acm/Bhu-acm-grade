package com.acmgrade.web.sync.dto;

import com.acmgrade.domain.shared.enums.PlatformSyncStatus;
import com.acmgrade.domain.shared.enums.PlatformType;
import java.time.Instant;

public record PlatformSyncLogResponse(
        Long id,
        Long studentId,
        Long periodId,
        PlatformType platform,
        String identifier,
        PlatformSyncStatus status,
        String requestedBy,
        String errorMessage,
        String rawResponse,
        Instant startedAt,
        Instant finishedAt,
        Instant createdAt) {
}
