package com.acmgrade.web.sync;

import com.acmgrade.domain.shared.enums.PlatformDataSourceType;
import com.acmgrade.domain.shared.enums.PlatformType;
import com.acmgrade.infra.persistence.entity.CodeforcesRecordEntity;
import com.acmgrade.infra.persistence.entity.ExamPeriodEntity;
import com.acmgrade.infra.persistence.entity.NowcoderContestEntity;
import com.acmgrade.infra.persistence.entity.NowcoderScoreEntity;
import com.acmgrade.infra.persistence.entity.StudentEntity;
import com.acmgrade.infra.persistence.repository.CodeforcesRecordRepository;
import com.acmgrade.infra.persistence.repository.ExamPeriodRepository;
import com.acmgrade.infra.persistence.repository.NowcoderContestRepository;
import com.acmgrade.infra.persistence.repository.NowcoderScoreRepository;
import com.acmgrade.web.audit.AuditLogService;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class PlatformSyncJob {

    private final PlatformSyncLogService logService;
    private final CodeforcesRecordRepository codeforcesRecordRepository;
    private final CodeforcesAdapter codeforcesAdapter;
    private final NowcoderAdapter nowcoderAdapter;
    private final NowcoderContestRepository nowcoderContestRepository;
    private final NowcoderScoreRepository nowcoderScoreRepository;
    private final ExamPeriodRepository examPeriodRepository;
    private final AuditLogService auditLogService;

    public PlatformSyncJob(PlatformSyncLogService logService,
                           CodeforcesRecordRepository codeforcesRecordRepository,
                           CodeforcesAdapter codeforcesAdapter,
                           NowcoderAdapter nowcoderAdapter,
                           NowcoderContestRepository nowcoderContestRepository,
                           NowcoderScoreRepository nowcoderScoreRepository,
                           ExamPeriodRepository examPeriodRepository,
                           AuditLogService auditLogService) {
        this.logService = logService;
        this.codeforcesRecordRepository = codeforcesRecordRepository;
        this.codeforcesAdapter = codeforcesAdapter;
        this.nowcoderAdapter = nowcoderAdapter;
        this.nowcoderContestRepository = nowcoderContestRepository;
        this.nowcoderScoreRepository = nowcoderScoreRepository;
        this.examPeriodRepository = examPeriodRepository;
        this.auditLogService = auditLogService;
    }

    @Async
    @Transactional
    public void executeCodeforcesSync(Long logId, String handle, Long periodId, Long studentId, Long recordId) {
        logService.markRunning(logId);
        try {
            if (handle == null || handle.isBlank()) {
                logService.markFailed(logId, "Codeforces handle 为空", null);
                return;
            }
            CodeforcesSyncResult result = codeforcesAdapter.fetchStudent(handle);
            if (recordId != null) {
                CodeforcesRecordEntity record = codeforcesRecordRepository.findById(recordId).orElseThrow();
                if (Boolean.TRUE.equals(record.getManualOverride()) && record.getSource() != PlatformDataSourceType.MANUAL) {
                    logService.markFailed(logId, "人工覆盖数据不能被同步覆盖", result.rawResponse());
                    return;
                }
                record.setTotalSolved(result.totalSolved());
                record.setDifficultyStats(result.difficultyStats());
                record.setRating(result.rating());
                record.setMaxRating(result.maxRating());
                record.setContestCount(result.contestCount());
                record.setSource(PlatformDataSourceType.API);
                record.setManualOverride(false);
                record.setRawData(result.rawResponse());
                codeforcesRecordRepository.save(record);
            }
            logService.markSuccess(logId, result.rawResponse());
            auditLogService.record("CODEFORCES_SYNC", "sync", String.valueOf(logId), null, result.rawResponse());
        } catch (Exception ex) {
            logService.markFailed(logId, ex.getMessage(), null);
        }
    }

    @Async
    @Transactional
    public void executeCodeforcesPeriodSync(Long logId, Long periodId, List<StudentEntity> students) {
        logService.markRunning(logId);
        StringBuilder raw = new StringBuilder();
        try {
            for (StudentEntity student : students) {
                CodeforcesSyncResult result = codeforcesAdapter.fetchStudent(student.getCodeforcesHandle());
                CodeforcesRecordEntity record = codeforcesRecordRepository.findByPeriodIdAndStudentId(periodId, student.getId())
                        .orElseGet(CodeforcesRecordEntity::new);
                if (record.getId() != null && Boolean.TRUE.equals(record.getManualOverride()) && record.getSource() != PlatformDataSourceType.MANUAL) {
                    continue;
                }
                record.setPeriodId(periodId);
                record.setStudentId(student.getId());
                record.setTotalSolved(result.totalSolved());
                record.setDifficultyStats(result.difficultyStats());
                record.setRating(result.rating());
                record.setMaxRating(result.maxRating());
                record.setContestCount(result.contestCount());
                record.setSource(PlatformDataSourceType.API);
                record.setManualOverride(false);
                record.setRawData(result.rawResponse());
                codeforcesRecordRepository.save(record);
                raw.append(result.rawResponse()).append('\n');
            }
            logService.markSuccess(logId, raw.toString());
        } catch (Exception ex) {
            logService.markFailed(logId, ex.getMessage(), raw.toString());
        }
    }

    @Async
    @Transactional
    public void executeNowcoderStudentSync(Long logId, StudentEntity student) {
        logService.markRunning(logId);
        String userKey = resolveUserKey(student);
        if (userKey == null) {
            logService.markFailed(logId, "Nowcoder 账号为空", null);
            return;
        }
        try {
            NowcoderUserRecordsResult bundle = nowcoderAdapter.fetchUserRecords(userKey, null, null);
            StringBuilder raw = new StringBuilder(bundle.rawJson());
            for (NowcoderPaperRecord record : bundle.records()) {
                upsertNowcoderRecord(student, record, raw, userKey, null);
            }
            logService.markSuccess(logId, raw.toString());
            auditLogService.record("NOWCODER_SYNC", "sync", String.valueOf(logId), null, raw.toString());
        } catch (Exception ex) {
            logService.markFailed(logId, ex.getMessage(), null);
        }
    }

    @Async
    @Transactional
    public void executeNowcoderPeriodSync(Long logId, ExamPeriodEntity period, List<StudentEntity> students) {
        logService.markRunning(logId);
        StringBuilder raw = new StringBuilder();
        long start = period.getStartDate().atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli();
        long end = period.getEndDate().plusDays(1).atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli() - 1;
        try {
            for (StudentEntity student : students) {
                String userKey = resolveUserKey(student);
                if (userKey == null) {
                    continue;
                }
                NowcoderUserRecordsResult bundle = nowcoderAdapter.fetchUserRecords(userKey, start, end);
                raw.append(bundle.rawJson()).append('\n');
                for (NowcoderPaperRecord record : bundle.records()) {
                    upsertNowcoderRecord(student, record, raw, userKey, period.getId());
                }
            }
            logService.markSuccess(logId, raw.toString());
            auditLogService.record("NOWCODER_SYNC", "sync", String.valueOf(logId), null, raw.toString());
        } catch (Exception ex) {
            logService.markFailed(logId, ex.getMessage(), raw.toString());
        }
    }

    private void upsertNowcoderRecord(StudentEntity student,
                                      NowcoderPaperRecord record,
                                      StringBuilder raw,
                                      String userKey,
                                      Long fixedPeriodId) {
        if (record.paperId() == null) {
            return;
        }
        LocalDate contestDate = resolveContestDate(record);
        ExamPeriodEntity period = fixedPeriodId != null
                ? examPeriodRepository.findById(fixedPeriodId).orElse(null)
                : resolvePeriod(contestDate);
        if (period == null) {
            return;
        }
        NowcoderPaperRecord detail = nowcoderAdapter.fetchPaperRecord(userKey, record.paperId());
        NowcoderContestEntity contest = nowcoderContestRepository.findByPeriodIdAndPaperId(period.getId(), record.paperId())
                .orElseGet(NowcoderContestEntity::new);
        contest.setPeriodId(period.getId());
        contest.setPaperId(record.paperId());
        contest.setName(defaultText(record.paperName(), "Nowcoder Paper " + record.paperId()));
        contest.setContestDate(contestDate);
        contest.setParticipantCount(Math.max(defaultInt(record.paperOpenCount(), record.questionCount(), 1), 1));
        contest.setSourceUrl(defaultText(record.reportLink(), null));
        contest = nowcoderContestRepository.save(contest);

        NowcoderScoreEntity score = nowcoderScoreRepository.findByContestIdAndStudentId(contest.getId(), student.getId())
                .orElseGet(NowcoderScoreEntity::new);
        if (score.getId() != null && Boolean.TRUE.equals(score.getManualOverride()) && score.getSource() != PlatformDataSourceType.MANUAL) {
            return;
        }
        score.setContestId(contest.getId());
        score.setStudentId(student.getId());
        score.setRank(record.numberRank());
        score.setSolvedCount(defaultInt(record.rightCount(), record.questionCount(), 0));
        score.setSource(PlatformDataSourceType.API);
        score.setManualOverride(false);
        score.setRawData(mergeRaw(record.rawJson(), detail == null ? null : detail.rawJson(), userKey, contest.getPaperId()));
        score.setRemark(null);
        score.setUpdatedBy(student.getStudentNo());
        nowcoderScoreRepository.save(score);
        raw.append(score.getRawData()).append('\n');
    }

    private String resolveUserKey(StudentEntity student) {
        if (student.getNowcoderUserId() != null && !student.getNowcoderUserId().isBlank()) {
            return student.getNowcoderUserId();
        }
        if (student.getNowcoderHandle() != null && !student.getNowcoderHandle().isBlank()) {
            return student.getNowcoderHandle();
        }
        return null;
    }

    private LocalDate resolveContestDate(NowcoderPaperRecord record) {
        if (record.finishedAt() != null) {
            return record.finishedAt().atZone(ZoneOffset.UTC).toLocalDate();
        }
        if (record.createdAt() != null) {
            return record.createdAt().atZone(ZoneOffset.UTC).toLocalDate();
        }
        return LocalDate.now(ZoneOffset.UTC);
    }

    private ExamPeriodEntity resolvePeriod(LocalDate contestDate) {
        return examPeriodRepository.findAll().stream()
                .filter(period -> !contestDate.isBefore(period.getStartDate()) && !contestDate.isAfter(period.getEndDate()))
                .findFirst()
                .orElseGet(() -> examPeriodRepository.findAll().stream()
                        .filter(period -> period.getStatus() == com.acmgrade.domain.shared.enums.ExamPeriodStatus.ACTIVE)
                        .findFirst()
                        .orElse(null));
    }

    private String mergeRaw(String recordJson, String detailJson, String userKey, Long paperId) {
        StringBuilder builder = new StringBuilder();
        builder.append("{\"userKey\":\"").append(safe(userKey)).append("\",\"paperId\":").append(paperId).append(",\"record\":");
        builder.append(recordJson == null ? "null" : recordJson);
        builder.append(",\"detail\":");
        builder.append(detailJson == null ? "null" : detailJson);
        builder.append('}');
        return builder.toString();
    }

    private int defaultInt(Integer primary, Integer fallback, int defaultValue) {
        if (primary != null) {
            return primary;
        }
        if (fallback != null) {
            return fallback;
        }
        return defaultValue;
    }

    private String defaultText(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value;
    }

    private String safe(String value) {
        return value == null ? "" : value.replace("\"", "'");
    }
}
