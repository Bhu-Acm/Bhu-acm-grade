package com.acmgrade.web.sync;

import com.acmgrade.web.sync.dto.PlatformSyncLogResponse;

public interface PlatformSyncService {

    PlatformSyncLogResponse syncCodeforcesRecord(Long recordId);

    PlatformSyncLogResponse syncCodeforcesStudent(Long studentId);

    PlatformSyncLogResponse syncCodeforcesPeriod(Long periodId);

    PlatformSyncLogResponse syncNowcoderStudent(Long studentId);

    PlatformSyncLogResponse syncNowcoderPeriod(Long periodId);

    PlatformSyncLogResponse retry(Long logId);
}
