package com.acmgrade.web.periods;

import com.acmgrade.common.api.ApiPageResponse;
import com.acmgrade.common.exception.BusinessException;
import com.acmgrade.common.exception.ErrorCode;
import com.acmgrade.domain.shared.enums.ExamPeriodStatus;
import com.acmgrade.infra.persistence.entity.ExamPeriodEntity;
import com.acmgrade.infra.persistence.repository.ExamPeriodRepository;
import com.acmgrade.web.audit.AuditLogService;
import com.acmgrade.web.periods.dto.ExamPeriodCreateRequest;
import com.acmgrade.web.periods.dto.ExamPeriodQueryRequest;
import com.acmgrade.web.periods.dto.ExamPeriodResponse;
import com.acmgrade.web.periods.dto.ExamPeriodUpdateRequest;
import java.time.LocalDate;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ExamPeriodServiceImpl implements ExamPeriodService {

    private final ExamPeriodRepository examPeriodRepository;
    private final AuditLogService auditLogService;

    public ExamPeriodServiceImpl(ExamPeriodRepository examPeriodRepository, AuditLogService auditLogService) {
        this.examPeriodRepository = examPeriodRepository;
        this.auditLogService = auditLogService;
    }

    @Override
    @Transactional(readOnly = true)
    public ApiPageResponse<ExamPeriodResponse> list(ExamPeriodQueryRequest request) {
        Pageable pageable = PageRequest.of(request.page(), request.size(), Sort.by(Sort.Direction.DESC, "startDate"));
        Specification<ExamPeriodEntity> spec = Specification.where(keywordSpec(request.keyword()))
                .and(statusSpec(request.status()));
        var page = examPeriodRepository.findAll(spec, pageable);
        return new ApiPageResponse<>(
                page.getContent().stream().map(this::toResponse).toList(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages());
    }

    @Override
    @Transactional(readOnly = true)
    public ExamPeriodResponse get(Long id) {
        return toResponse(findPeriod(id));
    }

    @Override
    @Transactional
    public ExamPeriodResponse create(ExamPeriodCreateRequest request) {
        validateDates(request.startDate(), request.endDate());
        String name = normalize(request.name());
        if (examPeriodRepository.existsByName(name)) {
            throw new BusinessException(ErrorCode.PERIOD_ALREADY_EXISTS);
        }
        ExamPeriodEntity entity = new ExamPeriodEntity();
        entity.setName(name);
        entity.setStartDate(request.startDate());
        entity.setEndDate(request.endDate());
        entity.setRuleVersionId(request.ruleVersionId());
        entity.setStatus(ExamPeriodStatus.DRAFT);
        ExamPeriodEntity saved = examPeriodRepository.save(entity);
        auditLogService.record("PERIOD_CREATE", "periods", String.valueOf(saved.getId()), null, toResponse(saved));
        return toResponse(saved);
    }

    @Override
    @Transactional
    public ExamPeriodResponse update(Long id, ExamPeriodUpdateRequest request) {
        validateDates(request.startDate(), request.endDate());
        ExamPeriodEntity entity = findPeriod(id);
        ensureEditable(entity);
        ExamPeriodResponse before = toResponse(entity);
        String name = normalize(request.name());
        if (!entity.getName().equals(name) && examPeriodRepository.existsByName(name)) {
            throw new BusinessException(ErrorCode.PERIOD_ALREADY_EXISTS);
        }
        entity.setName(name);
        entity.setStartDate(request.startDate());
        entity.setEndDate(request.endDate());
        entity.setRuleVersionId(request.ruleVersionId());
        ExamPeriodEntity saved = examPeriodRepository.save(entity);
        auditLogService.record("PERIOD_UPDATE", "periods", String.valueOf(saved.getId()), before, toResponse(saved));
        return toResponse(saved);
    }

    @Override
    @Transactional
    public ExamPeriodResponse close(Long id) {
        ExamPeriodEntity entity = findPeriod(id);
        if (entity.getStatus() == ExamPeriodStatus.CLOSED) {
            throw new BusinessException(ErrorCode.PERIOD_STATUS_INVALID);
        }
        ExamPeriodResponse before = toResponse(entity);
        entity.setStatus(ExamPeriodStatus.CLOSED);
        ExamPeriodEntity saved = examPeriodRepository.save(entity);
        auditLogService.record("PERIOD_CLOSE", "periods", String.valueOf(saved.getId()), before, toResponse(saved));
        return toResponse(saved);
    }

    @Override
    @Transactional
    public ExamPeriodResponse reopen(Long id) {
        ExamPeriodEntity entity = findPeriod(id);
        if (entity.getStatus() != ExamPeriodStatus.CLOSED) {
            throw new BusinessException(ErrorCode.PERIOD_STATUS_INVALID);
        }
        ExamPeriodResponse before = toResponse(entity);
        entity.setStatus(ExamPeriodStatus.ACTIVE);
        ExamPeriodEntity saved = examPeriodRepository.save(entity);
        auditLogService.record("PERIOD_REOPEN", "periods", String.valueOf(saved.getId()), before, toResponse(saved));
        return toResponse(saved);
    }

    private ExamPeriodEntity findPeriod(Long id) {
        return examPeriodRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.PERIOD_NOT_FOUND));
    }

    private void ensureEditable(ExamPeriodEntity entity) {
        if (entity.getStatus() == ExamPeriodStatus.CLOSED) {
            throw new BusinessException(ErrorCode.PERIOD_LOCKED);
        }
    }

    private void validateDates(LocalDate startDate, LocalDate endDate) {
        if (startDate.isAfter(endDate)) {
            throw new BusinessException(ErrorCode.PERIOD_INVALID_DATE_RANGE);
        }
    }

    private String normalize(String value) {
        if (value == null || value.isBlank()) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, "名称不能为空");
        }
        return value.trim();
    }

    private ExamPeriodResponse toResponse(ExamPeriodEntity entity) {
        return new ExamPeriodResponse(
                entity.getId(),
                entity.getName(),
                entity.getStartDate(),
                entity.getEndDate(),
                entity.getStatus(),
                entity.getRuleVersionId(),
                entity.getCreatedAt(),
                entity.getUpdatedAt());
    }

    private Specification<ExamPeriodEntity> keywordSpec(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return (root, query, cb) -> cb.conjunction();
        }
        String pattern = "%" + keyword.trim().toLowerCase() + "%";
        return (root, query, cb) -> cb.like(cb.lower(root.get("name")), pattern);
    }

    private Specification<ExamPeriodEntity> statusSpec(ExamPeriodStatus status) {
        if (status == null) {
            return (root, query, cb) -> cb.conjunction();
        }
        return (root, query, cb) -> cb.equal(root.get("status"), status);
    }
}
