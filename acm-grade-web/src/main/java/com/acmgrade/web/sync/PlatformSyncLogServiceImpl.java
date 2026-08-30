package com.acmgrade.web.sync;

import com.acmgrade.common.api.ApiPageResponse;
import com.acmgrade.common.exception.BusinessException;
import com.acmgrade.common.exception.ErrorCode;
import com.acmgrade.domain.shared.enums.PlatformSyncStatus;
import com.acmgrade.domain.shared.enums.PlatformType;
import com.acmgrade.infra.persistence.entity.PlatformSyncLogEntity;
import com.acmgrade.infra.persistence.repository.PlatformSyncLogRepository;
import com.acmgrade.web.sync.dto.PlatformSyncLogQueryRequest;
import com.acmgrade.web.sync.dto.PlatformSyncLogResponse;
import java.time.Clock;
import java.time.Instant;
import java.util.Objects;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PlatformSyncLogServiceImpl implements PlatformSyncLogService {

    private final PlatformSyncLogRepository repository;
    private final Clock clock;

    public PlatformSyncLogServiceImpl(PlatformSyncLogRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    @Override
    @Transactional
    public PlatformSyncLogResponse createPending(PlatformType platform, Long studentId, Long periodId, String identifier) {
        PlatformSyncLogEntity entity = new PlatformSyncLogEntity();
        entity.setPlatform(platform);
        entity.setStudentId(studentId);
        entity.setPeriodId(periodId);
        entity.setIdentifier(identifier);
        entity.setStatus(PlatformSyncStatus.PENDING);
        entity.setRequestedBy(currentUser());
        entity.setCreatedAt(Instant.now(clock));
        return toResponse(repository.save(entity));
    }

    @Override
    @Transactional
    public PlatformSyncLogResponse markRunning(Long logId) {
        PlatformSyncLogEntity entity = find(logId);
        entity.setStatus(PlatformSyncStatus.RUNNING);
        entity.setStartedAt(Instant.now(clock));
        return toResponse(repository.save(entity));
    }

    @Override
    @Transactional
    public PlatformSyncLogResponse markSuccess(Long logId, String rawResponse) {
        PlatformSyncLogEntity entity = find(logId);
        entity.setStatus(PlatformSyncStatus.SUCCESS);
        entity.setRawResponse(rawResponse);
        entity.setFinishedAt(Instant.now(clock));
        entity.setErrorMessage(null);
        return toResponse(repository.save(entity));
    }

    @Override
    @Transactional
    public PlatformSyncLogResponse markFailed(Long logId, String message, String rawResponse) {
        PlatformSyncLogEntity entity = find(logId);
        entity.setStatus(PlatformSyncStatus.FAILED);
        entity.setErrorMessage(message);
        entity.setRawResponse(rawResponse);
        entity.setFinishedAt(Instant.now(clock));
        return toResponse(repository.save(entity));
    }

    @Override
    @Transactional(readOnly = true)
    public PlatformSyncLogResponse get(Long logId) {
        return toResponse(find(logId));
    }

    @Override
    @Transactional(readOnly = true)
    public ApiPageResponse<PlatformSyncLogResponse> list(PlatformSyncLogQueryRequest request) {
        Pageable pageable = PageRequest.of(request.page(), request.size(), Sort.by(Sort.Direction.DESC, "createdAt"));
        var page = repository.findAll((root, query, cb) -> {
            var predicates = new java.util.ArrayList<jakarta.persistence.criteria.Predicate>();
            if (request.platform() != null) {
                predicates.add(cb.equal(root.get("platform"), request.platform()));
            }
            if (request.status() != null) {
                predicates.add(cb.equal(root.get("status"), request.status()));
            }
            return cb.and(predicates.toArray(jakarta.persistence.criteria.Predicate[]::new));
        }, pageable);
        return new ApiPageResponse<>(page.getContent().stream().map(this::toResponse).toList(),
                page.getNumber(), page.getSize(), page.getTotalElements(), page.getTotalPages());
    }

    @Override
    @Transactional
    public PlatformSyncLogResponse retry(Long logId) {
        PlatformSyncLogEntity entity = find(logId);
        entity.setStatus(PlatformSyncStatus.PENDING);
        entity.setErrorMessage(null);
        entity.setFinishedAt(null);
        entity.setStartedAt(null);
        return toResponse(repository.save(entity));
    }

    private PlatformSyncLogEntity find(Long logId) {
        return repository.findById(logId).orElseThrow(() -> new BusinessException(ErrorCode.PLATFORM_SYNC_LOG_NOT_FOUND));
    }

    private PlatformSyncLogResponse toResponse(PlatformSyncLogEntity entity) {
        return new PlatformSyncLogResponse(entity.getId(), entity.getStudentId(), entity.getPeriodId(), entity.getPlatform(),
                entity.getIdentifier(), entity.getStatus(), entity.getRequestedBy(), entity.getErrorMessage(),
                entity.getRawResponse(), entity.getStartedAt(), entity.getFinishedAt(), entity.getCreatedAt());
    }

    private String currentUser() {
        var authentication = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        return authentication == null ? null : authentication.getName();
    }
}
