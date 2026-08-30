package com.acmgrade.web.sync;

import com.acmgrade.domain.shared.enums.PlatformDataSourceType;
import com.acmgrade.domain.shared.enums.PlatformSyncStatus;
import com.acmgrade.domain.shared.enums.PlatformType;
import com.acmgrade.infra.persistence.entity.CodeforcesRecordEntity;
import com.acmgrade.infra.persistence.entity.PlatformSyncLogEntity;
import com.acmgrade.infra.persistence.entity.StudentEntity;
import com.acmgrade.infra.persistence.repository.CodeforcesRecordRepository;
import com.acmgrade.infra.persistence.repository.ExamPeriodRepository;
import com.acmgrade.infra.persistence.repository.NowcoderContestRepository;
import com.acmgrade.infra.persistence.repository.NowcoderScoreRepository;
import com.acmgrade.infra.persistence.repository.PlatformSyncLogRepository;
import com.acmgrade.infra.persistence.repository.StudentRepository;
import com.acmgrade.web.audit.AuditLogService;
import com.acmgrade.web.sync.dto.PlatformSyncLogResponse;
import java.util.List;
import java.util.Objects;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PlatformSyncServiceImpl implements PlatformSyncService {

    private final PlatformSyncLogService logService;
    private final PlatformSyncLogRepository logRepository;
    private final StudentRepository studentRepository;
    private final CodeforcesRecordRepository codeforcesRecordRepository;
    private final ExamPeriodRepository examPeriodRepository;
    private final NowcoderContestRepository nowcoderContestRepository;
    private final NowcoderScoreRepository nowcoderScoreRepository;
    private final CodeforcesAdapter codeforcesAdapter;
    private final NowcoderAdapter nowcoderAdapter;
    private final AuditLogService auditLogService;

    public PlatformSyncServiceImpl(PlatformSyncLogService logService,
                                   PlatformSyncLogRepository logRepository,
                                   StudentRepository studentRepository,
                                   CodeforcesRecordRepository codeforcesRecordRepository,
                                   ExamPeriodRepository examPeriodRepository,
                                   NowcoderContestRepository nowcoderContestRepository,
                                   NowcoderScoreRepository nowcoderScoreRepository,
                                   CodeforcesAdapter codeforcesAdapter,
                                   NowcoderAdapter nowcoderAdapter,
                                   AuditLogService auditLogService) {
        this.logService = logService;
        this.logRepository = logRepository;
        this.studentRepository = studentRepository;
        this.codeforcesRecordRepository = codeforcesRecordRepository;
        this.examPeriodRepository = examPeriodRepository;
        this.nowcoderContestRepository = nowcoderContestRepository;
        this.nowcoderScoreRepository = nowcoderScoreRepository;
        this.codeforcesAdapter = codeforcesAdapter;
        this.nowcoderAdapter = nowcoderAdapter;
        this.auditLogService = auditLogService;
    }

    @Override
    @Transactional
    public PlatformSyncLogResponse syncCodeforcesRecord(Long recordId) {
        CodeforcesRecordEntity record = codeforcesRecordRepository.findById(recordId).orElseThrow();
        StudentEntity student = studentRepository.findById(record.getStudentId()).orElseThrow();
        PlatformSyncLogResponse log = logService.createPending(PlatformType.CODEFORCES, student.getId(), record.getPeriodId(), student.getCodeforcesHandle());
        executeCodeforcesSync(log.id(), student.getCodeforcesHandle(), record.getPeriodId(), student.getId(), record.getId());
        return logService.get(log.id());
    }

    @Override
    @Transactional
    public PlatformSyncLogResponse syncCodeforcesStudent(Long studentId) {
        StudentEntity student = studentRepository.findById(studentId).orElseThrow();
        PlatformSyncLogResponse log = logService.createPending(PlatformType.CODEFORCES, studentId, null, student.getCodeforcesHandle());
        executeCodeforcesSync(log.id(), student.getCodeforcesHandle(), null, studentId, null);
        return logService.get(log.id());
    }

    @Override
    @Transactional
    public PlatformSyncLogResponse syncCodeforcesPeriod(Long periodId) {
        if (examPeriodRepository.findById(periodId).isEmpty()) {
            throw new IllegalArgumentException("period not found");
        }
        PlatformSyncLogResponse log = logService.createPending(PlatformType.CODEFORCES, null, periodId, "period:" + periodId);
        executeCodeforcesPeriodSync(log.id(), periodId);
        return logService.get(log.id());
    }

    @Override
    @Transactional
    public PlatformSyncLogResponse syncNowcoderStudent(Long studentId) {
        StudentEntity student = studentRepository.findById(studentId).orElseThrow();
        PlatformSyncLogResponse log = logService.createPending(PlatformType.NOWCODER, studentId, null, student.getNowcoderHandle());
        executeNowcoderSync(log.id(), student.getNowcoderHandle(), student.getNowcoderUserId(), studentId, null);
        return logService.get(log.id());
    }

    @Override
    @Transactional
    public PlatformSyncLogResponse syncNowcoderPeriod(Long periodId) {
        if (examPeriodRepository.findById(periodId).isEmpty()) {
            throw new IllegalArgumentException("period not found");
        }
        PlatformSyncLogResponse log = logService.createPending(PlatformType.NOWCODER, null, periodId, "period:" + periodId);
        executeNowcoderPeriodSync(log.id(), periodId);
        return logService.get(log.id());
    }

    @Override
    @Transactional
    public PlatformSyncLogResponse retry(Long logId) {
        PlatformSyncLogEntity log = logRepository.findById(logId).orElseThrow();
        PlatformSyncLogResponse reset = logService.retry(logId);
        if (log.getPlatform() == PlatformType.CODEFORCES) {
            if (log.getStudentId() != null && log.getPeriodId() != null && log.getIdentifier() != null && log.getIdentifier().startsWith("record:")) {
                return syncCodeforcesRecord(Long.parseLong(log.getIdentifier().substring("record:".length())));
            }
            if (log.getStudentId() != null) {
                return syncCodeforcesStudent(log.getStudentId());
            }
            if (log.getPeriodId() != null) {
                return syncCodeforcesPeriod(log.getPeriodId());
            }
        }
        if (log.getPlatform() == PlatformType.NOWCODER) {
            if (log.getStudentId() != null) {
                return syncNowcoderStudent(log.getStudentId());
            }
            if (log.getPeriodId() != null) {
                return syncNowcoderPeriod(log.getPeriodId());
            }
        }
        return reset;
    }

    @Async
    @Transactional
    protected void executeCodeforcesSync(Long logId, String handle, Long periodId, Long studentId, Long recordId) {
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
    protected void executeCodeforcesPeriodSync(Long logId, Long periodId) {
        logService.markRunning(logId);
        StringBuilder raw = new StringBuilder();
        try {
            List<StudentEntity> students = studentRepository.findAll().stream().filter(student -> student.getCodeforcesHandle() != null && !student.getCodeforcesHandle().isBlank()).toList();
            for (StudentEntity student : students) {
                CodeforcesSyncResult result = codeforcesAdapter.fetchStudent(student.getCodeforcesHandle());
                CodeforcesRecordEntity record = codeforcesRecordRepository.findByPeriodIdAndStudentId(periodId, student.getId()).orElseGet(CodeforcesRecordEntity::new);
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
                raw.append(result.rawResponse()).append("\n");
            }
            logService.markSuccess(logId, raw.toString());
        } catch (Exception ex) {
            logService.markFailed(logId, ex.getMessage(), raw.toString());
        }
    }

    @Async
    @Transactional
    protected void executeNowcoderSync(Long logId, String handle, String userId, Long studentId, Long periodId) {
        logService.markRunning(logId);
        try {
            NowcoderSyncResult result = nowcoderAdapter.fetchStudent(handle, userId);
            logService.markSuccess(logId, result.rawResponse());
            auditLogService.record("NOWCODER_SYNC", "sync", String.valueOf(logId), null, result.rawResponse());
        } catch (Exception ex) {
            logService.markFailed(logId, ex.getMessage(), null);
        }
    }

    @Async
    @Transactional
    protected void executeNowcoderPeriodSync(Long logId, Long periodId) {
        logService.markRunning(logId);
        try {
            List<StudentEntity> students = studentRepository.findAll().stream().filter(student -> student.getNowcoderHandle() != null && !student.getNowcoderHandle().isBlank()).toList();
            StringBuilder raw = new StringBuilder();
            for (StudentEntity student : students) {
                NowcoderSyncResult result = nowcoderAdapter.fetchStudent(student.getNowcoderHandle(), student.getNowcoderUserId());
                raw.append(result.rawResponse()).append("\n");
            }
            logService.markSuccess(logId, raw.toString());
        } catch (Exception ex) {
            logService.markFailed(logId, ex.getMessage(), null);
        }
    }
}
