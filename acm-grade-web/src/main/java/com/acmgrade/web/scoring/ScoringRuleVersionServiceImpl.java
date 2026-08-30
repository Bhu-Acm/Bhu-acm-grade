package com.acmgrade.web.scoring;

import com.acmgrade.common.api.ApiPageResponse;
import com.acmgrade.common.exception.BusinessException;
import com.acmgrade.common.exception.ErrorCode;
import com.acmgrade.common.util.BigDecimalUtils;
import com.acmgrade.domain.shared.enums.MissingDataPolicy;
import com.acmgrade.domain.shared.enums.ScoringRuleStatus;
import com.acmgrade.infra.persistence.entity.ScoringRuleVersionEntity;
import com.acmgrade.infra.persistence.repository.ScoringRuleVersionRepository;
import com.acmgrade.web.audit.AuditLogService;
import com.acmgrade.web.scoring.dto.ScoreCalculationResponse;
import com.acmgrade.web.scoring.dto.ScoreSnapshotResponse;
import com.acmgrade.web.scoring.dto.ScoringRulePreviewRequest;
import com.acmgrade.web.scoring.dto.ScoringRuleVersionCreateRequest;
import com.acmgrade.web.scoring.dto.ScoringRuleVersionResponse;
import com.acmgrade.web.scoring.dto.ScoringRuleVersionUpdateRequest;
import com.acmgrade.web.scoring.model.WeightConfig;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ScoringRuleVersionServiceImpl implements ScoringRuleVersionService {

    private final ScoringRuleVersionRepository repository;
    private final ScoreConfigMapper configMapper;
    private final ScoreSnapshotService scoreSnapshotService;
    private final AuditLogService auditLogService;
    private final Clock clock;

    public ScoringRuleVersionServiceImpl(ScoringRuleVersionRepository repository,
                                         ScoreConfigMapper configMapper,
                                         ScoreSnapshotService scoreSnapshotService,
                                         AuditLogService auditLogService,
                                         Clock clock) {
        this.repository = repository;
        this.configMapper = configMapper;
        this.scoreSnapshotService = scoreSnapshotService;
        this.auditLogService = auditLogService;
        this.clock = clock;
    }

    @Override
    @Transactional(readOnly = true)
    public ApiPageResponse<ScoringRuleVersionResponse> list() {
        Pageable pageable = PageRequest.of(0, 100, Sort.by(Sort.Direction.DESC, "createdAt"));
        var page = repository.findAll(pageable);
        return new ApiPageResponse<>(
                page.getContent().stream().map(this::toResponse).toList(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages());
    }

    @Override
    @Transactional(readOnly = true)
    public ScoringRuleVersionResponse get(Long id) {
        return toResponse(findRule(id));
    }

    @Override
    @Transactional
    public ScoringRuleVersionResponse createDraft(ScoringRuleVersionCreateRequest request) {
        validateConfigs(request.weightsJson(), request.attendanceConfigJson(), request.nowcoderConfigJson(),
                request.codeforcesConfigJson(), request.levelsJson());
        if (repository.findByVersion(request.version()).isPresent()) {
            throw new BusinessException(ErrorCode.SCORING_RULE_INVALID, "版本号已存在");
        }
        ScoringRuleVersionEntity entity = new ScoringRuleVersionEntity();
        entity.setVersion(request.version());
        entity.setName(request.name());
        entity.setStatus(ScoringRuleStatus.DRAFT);
        entity.setWeights(request.weightsJson());
        entity.setAttendanceConfig(request.attendanceConfigJson());
        entity.setNowcoderConfig(request.nowcoderConfigJson());
        entity.setCodeforcesConfig(request.codeforcesConfigJson());
        entity.setLevels(request.levelsJson());
        entity.setMissingDataPolicy(request.missingDataPolicy());
        entity.setCreatedBy(currentUserName());
        entity.setCreatedAt(Instant.now(clock));
        ScoringRuleVersionEntity saved = repository.save(entity);
        auditLogService.record("SCORING_RULE_CREATE", "scoring-rules", String.valueOf(saved.getId()), null, toResponse(saved));
        return toResponse(saved);
    }

    @Override
    @Transactional
    public ScoringRuleVersionResponse update(Long id, ScoringRuleVersionUpdateRequest request) {
        ScoringRuleVersionEntity entity = findRule(id);
        if (entity.getStatus() != ScoringRuleStatus.DRAFT) {
            throw new BusinessException(ErrorCode.SCORING_RULE_INVALID, "已发布规则只能通过新版本修改");
        }
        validateConfigs(request.weightsJson(), request.attendanceConfigJson(), request.nowcoderConfigJson(),
                request.codeforcesConfigJson(), request.levelsJson());
        ScoringRuleVersionResponse before = toResponse(entity);
        entity.setName(request.name());
        entity.setWeights(request.weightsJson());
        entity.setAttendanceConfig(request.attendanceConfigJson());
        entity.setNowcoderConfig(request.nowcoderConfigJson());
        entity.setCodeforcesConfig(request.codeforcesConfigJson());
        entity.setLevels(request.levelsJson());
        entity.setMissingDataPolicy(request.missingDataPolicy());
        ScoringRuleVersionEntity saved = repository.save(entity);
        auditLogService.record("SCORING_RULE_UPDATE", "scoring-rules", String.valueOf(saved.getId()), before, toResponse(saved));
        return toResponse(saved);
    }

    @Override
    @Transactional
    public ScoringRuleVersionResponse publish(Long id) {
        ScoringRuleVersionEntity entity = findRule(id);
        ScoringRuleVersionResponse before = toResponse(entity);
        entity.setStatus(ScoringRuleStatus.PUBLISHED);
        entity.setPublishedAt(Instant.now(clock));
        ScoringRuleVersionEntity saved = repository.save(entity);
        auditLogService.record("SCORING_RULE_PUBLISH", "scoring-rules", String.valueOf(saved.getId()), before, toResponse(saved));
        return toResponse(saved);
    }

    @Override
    @Transactional
    public ScoringRuleVersionResponse archive(Long id) {
        ScoringRuleVersionEntity entity = findRule(id);
        ScoringRuleVersionResponse before = toResponse(entity);
        entity.setStatus(ScoringRuleStatus.ARCHIVED);
        ScoringRuleVersionEntity saved = repository.save(entity);
        auditLogService.record("SCORING_RULE_ARCHIVE", "scoring-rules", String.valueOf(saved.getId()), before, toResponse(saved));
        return toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public ScoreCalculationResponse preview(Long id, ScoringRulePreviewRequest request) {
        ScoringRuleVersionEntity rule = findRule(id);
        return scoreSnapshotService.preview(request.periodId(), rule);
    }

    @Override
    @Transactional(readOnly = true)
    public ApiPageResponse<ScoringRuleVersionResponse> history(Long id) {
        ScoringRuleVersionEntity rule = findRule(id);
        var items = repository.findAll(Sort.by(Sort.Direction.DESC, "createdAt")).stream()
                .filter(item -> Objects.equals(item.getVersion(), rule.getVersion()) || Objects.equals(item.getId(), rule.getId()))
                .map(this::toResponse)
                .toList();
        return new ApiPageResponse<>(items, 0, items.size(), items.size(), 1);
    }

    private ScoringRuleVersionEntity findRule(Long id) {
        return repository.findById(id).orElseThrow(() -> new BusinessException(ErrorCode.SCORING_RULE_NOT_FOUND));
    }

    private void validateConfigs(String weightsJson,
                                 String attendanceJson,
                                 String nowcoderJson,
                                 String codeforcesJson,
                                 String levelsJson) {
        try {
            WeightConfig weights = configMapper.readWeightConfig(weightsJson);
            BigDecimal sum = weights.attendanceWeight()
                    .add(weights.nowcoderWeight())
                    .add(weights.codeforcesWeight());
            if (sum.subtract(BigDecimal.ONE).abs().compareTo(new BigDecimal("0.0001")) > 0) {
                throw new BusinessException(ErrorCode.SCORING_RULE_INVALID, "权重之和必须等于 1");
            }
            configMapper.readAttendanceConfig(attendanceJson);
            configMapper.readNowcoderConfig(nowcoderJson);
            configMapper.readCodeforcesConfig(codeforcesJson);
            configMapper.readLevelBands(levelsJson);
        } catch (IllegalArgumentException ex) {
            throw new BusinessException(ErrorCode.SCORING_RULE_INVALID, ex.getMessage());
        }
    }

    private String currentUserName() {
        var authentication = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        return authentication == null ? null : authentication.getName();
    }

    private ScoringRuleVersionResponse toResponse(ScoringRuleVersionEntity entity) {
        return new ScoringRuleVersionResponse(
                entity.getId(),
                entity.getVersion(),
                entity.getName(),
                entity.getStatus(),
                entity.getWeights(),
                entity.getAttendanceConfig(),
                entity.getNowcoderConfig(),
                entity.getCodeforcesConfig(),
                entity.getLevels(),
                entity.getMissingDataPolicy(),
                entity.getPublishedAt(),
                entity.getCreatedBy(),
                entity.getCreatedAt());
    }
}
