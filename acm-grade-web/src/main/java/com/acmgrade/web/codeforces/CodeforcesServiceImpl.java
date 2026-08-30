package com.acmgrade.web.codeforces;

import com.acmgrade.common.api.ApiPageResponse;
import com.acmgrade.common.exception.BusinessException;
import com.acmgrade.common.exception.ErrorCode;
import com.acmgrade.domain.shared.enums.ExamPeriodStatus;
import com.acmgrade.domain.shared.enums.PlatformDataSourceType;
import com.acmgrade.infra.persistence.entity.CodeforcesRecordEntity;
import com.acmgrade.infra.persistence.repository.CodeforcesRecordRepository;
import com.acmgrade.infra.persistence.repository.ExamPeriodRepository;
import com.acmgrade.infra.persistence.repository.StudentRepository;
import com.acmgrade.web.audit.AuditLogService;
import com.acmgrade.web.codeforces.dto.CodeforcesRecordCreateRequest;
import com.acmgrade.web.codeforces.dto.CodeforcesRecordQueryRequest;
import com.acmgrade.web.codeforces.dto.CodeforcesRecordResponse;
import com.acmgrade.web.codeforces.dto.CodeforcesRecordUpdateRequest;
import jakarta.persistence.criteria.Predicate;
import java.util.Objects;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CodeforcesServiceImpl implements CodeforcesService {

    private final CodeforcesRecordRepository recordRepository;
    private final StudentRepository studentRepository;
    private final ExamPeriodRepository periodRepository;
    private final AuditLogService auditLogService;

    public CodeforcesServiceImpl(CodeforcesRecordRepository recordRepository,
                                 StudentRepository studentRepository,
                                 ExamPeriodRepository periodRepository,
                                 AuditLogService auditLogService) {
        this.recordRepository = recordRepository;
        this.studentRepository = studentRepository;
        this.periodRepository = periodRepository;
        this.auditLogService = auditLogService;
    }

    @Override
    @Transactional(readOnly = true)
    public ApiPageResponse<CodeforcesRecordResponse> listRecords(Long periodId, CodeforcesRecordQueryRequest request) {
        ensurePeriodExists(periodId);
        Pageable pageable = PageRequest.of(request.page(), request.size(), Sort.by(Sort.Direction.ASC, "studentId"));
        Specification<CodeforcesRecordEntity> spec = Specification.where(periodSpec(periodId)).and(keywordSpec(request.keyword()));
        var page = recordRepository.findAll(spec, pageable);
        return new ApiPageResponse<>(page.getContent().stream().map(this::toResponse).toList(),
                page.getNumber(), page.getSize(), page.getTotalElements(), page.getTotalPages());
    }

    @Override
    @Transactional
    public CodeforcesRecordResponse createRecord(Long periodId, CodeforcesRecordCreateRequest request) {
        ensureEditablePeriod(periodId);
        ensureStudentExists(request.studentId());
        if (recordRepository.existsByPeriodIdAndStudentId(periodId, request.studentId())) {
            throw new BusinessException(ErrorCode.CODEFORCES_ALREADY_EXISTS);
        }
        CodeforcesRecordEntity entity = new CodeforcesRecordEntity();
        apply(entity, periodId, request);
        CodeforcesRecordEntity saved = recordRepository.save(entity);
        auditLogService.record("CODEFORCES_RECORD_CREATE", "codeforces", String.valueOf(saved.getId()), null, toResponse(saved));
        return toResponse(saved);
    }

    @Override
    @Transactional
    public CodeforcesRecordResponse updateRecord(Long id, CodeforcesRecordUpdateRequest request) {
        CodeforcesRecordEntity entity = findRecord(id);
        ensureEditablePeriod(entity.getPeriodId());
        ensureStudentExists(request.studentId());
        if (entity.getManualOverride() && !Boolean.TRUE.equals(request.manualOverride()) && request.source() != PlatformDataSourceType.MANUAL) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, "人工覆盖数据不能被静默覆盖");
        }
        if (!Objects.equals(entity.getStudentId(), request.studentId())
                && recordRepository.existsByPeriodIdAndStudentId(entity.getPeriodId(), request.studentId())) {
            throw new BusinessException(ErrorCode.CODEFORCES_ALREADY_EXISTS);
        }
        CodeforcesRecordResponse before = toResponse(entity);
        apply(entity, entity.getPeriodId(), request);
        CodeforcesRecordEntity saved = recordRepository.save(entity);
        auditLogService.record("CODEFORCES_RECORD_UPDATE", "codeforces", String.valueOf(saved.getId()), before, toResponse(saved));
        return toResponse(saved);
    }

    @Override
    @Transactional
    public void deleteRecord(Long id) {
        CodeforcesRecordEntity entity = findRecord(id);
        ensureEditablePeriod(entity.getPeriodId());
        auditLogService.record("CODEFORCES_RECORD_DELETE", "codeforces", String.valueOf(id), toResponse(entity), null);
        recordRepository.delete(entity);
    }

    private void apply(CodeforcesRecordEntity entity, Long periodId, CodeforcesRecordCreateRequest request) {
        entity.setPeriodId(periodId);
        entity.setStudentId(request.studentId());
        entity.setTotalSolved(request.totalSolved());
        entity.setDifficultyStats(blankToNull(request.difficultyStats()));
        entity.setRating(request.rating());
        entity.setMaxRating(request.maxRating());
        entity.setContestCount(request.contestCount());
        entity.setSource(request.source());
        entity.setManualOverride(Boolean.TRUE.equals(request.manualOverride()) || request.source() == PlatformDataSourceType.MANUAL);
        entity.setOverrideReason(request.overrideReason());
        entity.setUpdatedBy(request.updatedBy());
        entity.setRawData(request.rawData());
    }

    private void apply(CodeforcesRecordEntity entity, Long periodId, CodeforcesRecordUpdateRequest request) {
        entity.setPeriodId(periodId);
        entity.setStudentId(request.studentId());
        entity.setTotalSolved(request.totalSolved());
        entity.setDifficultyStats(blankToNull(request.difficultyStats()));
        entity.setRating(request.rating());
        entity.setMaxRating(request.maxRating());
        entity.setContestCount(request.contestCount());
        entity.setSource(request.source());
        entity.setManualOverride(Boolean.TRUE.equals(request.manualOverride()) || request.source() == PlatformDataSourceType.MANUAL);
        entity.setOverrideReason(request.overrideReason());
        entity.setUpdatedBy(request.updatedBy());
        entity.setRawData(request.rawData());
    }

    private CodeforcesRecordEntity findRecord(Long id) {
        return recordRepository.findById(id).orElseThrow(() -> new BusinessException(ErrorCode.CODEFORCES_NOT_FOUND));
    }

    private void ensureStudentExists(Long studentId) {
        if (studentRepository.findById(studentId).isEmpty()) {
            throw new BusinessException(ErrorCode.STUDENT_NOT_FOUND);
        }
    }

    private void ensurePeriodExists(Long periodId) {
        if (periodRepository.findById(periodId).isEmpty()) {
            throw new BusinessException(ErrorCode.PERIOD_NOT_FOUND);
        }
    }

    private void ensureEditablePeriod(Long periodId) {
        ensurePeriodExists(periodId);
        if (periodRepository.findById(periodId).map(period -> period.getStatus() == ExamPeriodStatus.CLOSED).orElse(false)) {
            throw new BusinessException(ErrorCode.PERIOD_LOCKED);
        }
    }

    private Specification<CodeforcesRecordEntity> periodSpec(Long periodId) {
        return (root, query, cb) -> cb.equal(root.get("periodId"), periodId);
    }

    private Specification<CodeforcesRecordEntity> keywordSpec(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return (root, query, cb) -> cb.conjunction();
        }
        String pattern = "%" + keyword.trim().toLowerCase() + "%";
        return (root, query, cb) -> cb.or(
                cb.like(cb.lower(root.get("difficultyStats")), pattern),
                cb.like(cb.lower(root.get("rawData")), pattern));
    }

    private CodeforcesRecordResponse toResponse(CodeforcesRecordEntity entity) {
        return new CodeforcesRecordResponse(entity.getId(), entity.getPeriodId(), entity.getStudentId(), entity.getTotalSolved(),
                entity.getDifficultyStats(), entity.getRating(), entity.getMaxRating(), entity.getContestCount(),
                entity.getSource(), entity.getManualOverride(), entity.getOverrideReason(), entity.getUpdatedBy(),
                entity.getRawData(), entity.getCreatedAt(), entity.getUpdatedAt());
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
