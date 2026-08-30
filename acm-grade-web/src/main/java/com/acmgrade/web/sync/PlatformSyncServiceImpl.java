package com.acmgrade.web.sync;

import com.acmgrade.domain.shared.enums.PlatformType;
import com.acmgrade.infra.persistence.entity.CodeforcesRecordEntity;
import com.acmgrade.infra.persistence.entity.ExamPeriodEntity;
import com.acmgrade.infra.persistence.entity.PlatformSyncLogEntity;
import com.acmgrade.infra.persistence.entity.StudentEntity;
import com.acmgrade.infra.persistence.repository.CodeforcesRecordRepository;
import com.acmgrade.infra.persistence.repository.ExamPeriodRepository;
import com.acmgrade.infra.persistence.repository.PlatformSyncLogRepository;
import com.acmgrade.infra.persistence.repository.StudentRepository;
import com.acmgrade.web.sync.dto.PlatformSyncLogResponse;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PlatformSyncServiceImpl implements PlatformSyncService {

    private final PlatformSyncLogService logService;
    private final PlatformSyncLogRepository logRepository;
    private final StudentRepository studentRepository;
    private final CodeforcesRecordRepository codeforcesRecordRepository;
    private final ExamPeriodRepository examPeriodRepository;
    private final PlatformSyncJob syncJob;

    public PlatformSyncServiceImpl(PlatformSyncLogService logService,
                                   PlatformSyncLogRepository logRepository,
                                   StudentRepository studentRepository,
                                   CodeforcesRecordRepository codeforcesRecordRepository,
                                   ExamPeriodRepository examPeriodRepository,
                                   PlatformSyncJob syncJob) {
        this.logService = logService;
        this.logRepository = logRepository;
        this.studentRepository = studentRepository;
        this.codeforcesRecordRepository = codeforcesRecordRepository;
        this.examPeriodRepository = examPeriodRepository;
        this.syncJob = syncJob;
    }

    @Override
    @Transactional
    public PlatformSyncLogResponse syncCodeforcesRecord(Long recordId) {
        CodeforcesRecordEntity record = codeforcesRecordRepository.findById(recordId).orElseThrow();
        StudentEntity student = studentRepository.findById(record.getStudentId()).orElseThrow();
        PlatformSyncLogResponse log = logService.createPending(PlatformType.CODEFORCES, student.getId(), record.getPeriodId(), "record:" + recordId);
        syncJob.executeCodeforcesSync(log.id(), student.getCodeforcesHandle(), record.getPeriodId(), student.getId(), recordId);
        return logService.get(log.id());
    }

    @Override
    @Transactional
    public PlatformSyncLogResponse syncCodeforcesStudent(Long studentId) {
        StudentEntity student = studentRepository.findById(studentId).orElseThrow();
        ExamPeriodEntity period = resolveTargetPeriod();
        PlatformSyncLogResponse log = logService.createPending(PlatformType.CODEFORCES, studentId, period.getId(), student.getCodeforcesHandle());
        syncJob.executeCodeforcesPeriodSync(log.id(), period.getId(), List.of(student));
        return logService.get(log.id());
    }

    @Override
    @Transactional
    public PlatformSyncLogResponse syncCodeforcesPeriod(Long periodId) {
        ExamPeriodEntity period = examPeriodRepository.findById(periodId).orElseThrow();
        PlatformSyncLogResponse log = logService.createPending(PlatformType.CODEFORCES, null, periodId, "period:" + periodId);
        List<StudentEntity> students = studentRepository.findAll().stream()
                .filter(student -> student.getCodeforcesHandle() != null && !student.getCodeforcesHandle().isBlank())
                .toList();
        syncJob.executeCodeforcesPeriodSync(log.id(), periodId, students);
        return logService.get(log.id());
    }

    @Override
    @Transactional
    public PlatformSyncLogResponse syncNowcoderStudent(Long studentId) {
        StudentEntity student = studentRepository.findById(studentId).orElseThrow();
        PlatformSyncLogResponse log = logService.createPending(PlatformType.NOWCODER, studentId, null, student.getNowcoderUserId());
        syncJob.executeNowcoderStudentSync(log.id(), student);
        return logService.get(log.id());
    }

    @Override
    @Transactional
    public PlatformSyncLogResponse syncNowcoderPeriod(Long periodId) {
        ExamPeriodEntity period = examPeriodRepository.findById(periodId).orElseThrow();
        PlatformSyncLogResponse log = logService.createPending(PlatformType.NOWCODER, null, periodId, "period:" + periodId);
        List<StudentEntity> students = studentRepository.findAll().stream()
                .filter(student -> student.getNowcoderUserId() != null && !student.getNowcoderUserId().isBlank()
                        || student.getNowcoderHandle() != null && !student.getNowcoderHandle().isBlank())
                .toList();
        syncJob.executeNowcoderPeriodSync(log.id(), period, students);
        return logService.get(log.id());
    }

    @Override
    @Transactional
    public PlatformSyncLogResponse retry(Long logId) {
        PlatformSyncLogEntity log = logRepository.findById(logId).orElseThrow();
        logService.retry(logId);
        switch (log.getPlatform()) {
            case CODEFORCES -> {
                if (log.getIdentifier() != null && log.getIdentifier().startsWith("record:")) {
                    Long recordId = Long.parseLong(log.getIdentifier().substring("record:".length()));
                    CodeforcesRecordEntity record = codeforcesRecordRepository.findById(recordId).orElseThrow();
                    StudentEntity student = studentRepository.findById(record.getStudentId()).orElseThrow();
                    syncJob.executeCodeforcesSync(logId, student.getCodeforcesHandle(), record.getPeriodId(), student.getId(), recordId);
                } else if (log.getStudentId() != null) {
                    StudentEntity student = studentRepository.findById(log.getStudentId()).orElseThrow();
                    syncJob.executeCodeforcesPeriodSync(logId, log.getPeriodId(), List.of(student));
                } else if (log.getPeriodId() != null) {
                    List<StudentEntity> students = studentRepository.findAll().stream()
                            .filter(student -> student.getCodeforcesHandle() != null && !student.getCodeforcesHandle().isBlank())
                            .toList();
                    syncJob.executeCodeforcesPeriodSync(logId, log.getPeriodId(), students);
                }
            }
            case NOWCODER -> {
                if (log.getStudentId() != null) {
                    StudentEntity student = studentRepository.findById(log.getStudentId()).orElseThrow();
                    syncJob.executeNowcoderStudentSync(logId, student);
                } else if (log.getPeriodId() != null) {
                    ExamPeriodEntity period = examPeriodRepository.findById(log.getPeriodId()).orElseThrow();
                    List<StudentEntity> students = studentRepository.findAll().stream()
                            .filter(student -> student.getNowcoderUserId() != null && !student.getNowcoderUserId().isBlank()
                                    || student.getNowcoderHandle() != null && !student.getNowcoderHandle().isBlank())
                            .toList();
                    syncJob.executeNowcoderPeriodSync(logId, period, students);
                }
            }
        }
        return logService.get(logId);
    }

    private ExamPeriodEntity resolveTargetPeriod() {
        return examPeriodRepository.findAll().stream()
                .filter(period -> period.getStatus() == com.acmgrade.domain.shared.enums.ExamPeriodStatus.ACTIVE)
                .findFirst()
                .orElseGet(() -> examPeriodRepository.findAll().stream()
                        .sorted((a, b) -> b.getStartDate().compareTo(a.getStartDate()))
                        .findFirst()
                        .orElseThrow());
    }
}
