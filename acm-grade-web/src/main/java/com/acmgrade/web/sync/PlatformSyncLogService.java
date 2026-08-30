package com.acmgrade.web.sync;

import com.acmgrade.common.api.ApiPageResponse;
import com.acmgrade.domain.shared.enums.PlatformSyncStatus;
import com.acmgrade.domain.shared.enums.PlatformType;
import com.acmgrade.infra.persistence.entity.PlatformSyncLogEntity;
import com.acmgrade.web.sync.dto.PlatformSyncLogQueryRequest;
import com.acmgrade.web.sync.dto.PlatformSyncLogResponse;

public interface PlatformSyncLogService {

    PlatformSyncLogResponse createPending(PlatformType platform, Long studentId, Long periodId, String identifier);

    PlatformSyncLogResponse markRunning(Long logId);

    PlatformSyncLogResponse markSuccess(Long logId, String rawResponse);

    PlatformSyncLogResponse markFailed(Long logId, String message, String rawResponse);

    PlatformSyncLogResponse get(Long logId);

    ApiPageResponse<PlatformSyncLogResponse> list(PlatformSyncLogQueryRequest request);

    PlatformSyncLogResponse retry(Long logId);
}
