package com.acmgrade.web.nowcoder;

import com.acmgrade.common.api.ApiPageResponse;
import com.acmgrade.common.exception.BusinessException;
import com.acmgrade.common.exception.ErrorCode;
import com.acmgrade.domain.shared.enums.ExamPeriodStatus;
import com.acmgrade.domain.shared.enums.PlatformDataSourceType;
import com.acmgrade.infra.persistence.entity.NowcoderContestEntity;
import com.acmgrade.infra.persistence.entity.NowcoderScoreEntity;
import com.acmgrade.infra.persistence.repository.ExamPeriodRepository;
import com.acmgrade.infra.persistence.repository.NowcoderContestRepository;
import com.acmgrade.infra.persistence.repository.NowcoderScoreRepository;
import com.acmgrade.infra.persistence.repository.StudentRepository;
import com.acmgrade.web.audit.AuditLogService;
import com.acmgrade.web.nowcoder.dto.NowcoderContestCreateRequest;
import com.acmgrade.web.nowcoder.dto.NowcoderContestQueryRequest;
import com.acmgrade.web.nowcoder.dto.NowcoderContestResponse;
import com.acmgrade.web.nowcoder.dto.NowcoderContestUpdateRequest;
import com.acmgrade.web.nowcoder.dto.NowcoderScoreCreateRequest;
import com.acmgrade.web.nowcoder.dto.NowcoderScoreQueryRequest;
import com.acmgrade.web.nowcoder.dto.NowcoderScoreResponse;
import com.acmgrade.web.nowcoder.dto.NowcoderScoreUpdateRequest;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class NowcoderServiceImpl implements NowcoderService {

    private final NowcoderContestRepository contestRepository;
    private final NowcoderScoreRepository scoreRepository;
    private final StudentRepository studentRepository;
    private final ExamPeriodRepository periodRepository;
    private final AuditLogService auditLogService;

    public NowcoderServiceImpl(NowcoderContestRepository contestRepository,
                               NowcoderScoreRepository scoreRepository,
                               StudentRepository studentRepository,
                               ExamPeriodRepository periodRepository,
                               AuditLogService auditLogService) {
        this.contestRepository = contestRepository;
        this.scoreRepository = scoreRepository;
        this.studentRepository = studentRepository;
        this.periodRepository = periodRepository;
        this.auditLogService = auditLogService;
    }

    @Override
    @Transactional(readOnly = true)
    public ApiPageResponse<NowcoderContestResponse> listContests(Long periodId, NowcoderContestQueryRequest request) {
        ensurePeriodExists(periodId);
        Pageable pageable = PageRequest.of(request.page(), request.size(), Sort.by(Sort.Direction.DESC, "contestDate"));
        Specification<NowcoderContestEntity> spec = Specification.where(periodSpec(periodId)).and(keywordSpec(request.keyword()));
        var page = contestRepository.findAll(spec, pageable);
        return new ApiPageResponse<>(page.getContent().stream().map(this::toResponse).toList(),
                page.getNumber(), page.getSize(), page.getTotalElements(), page.getTotalPages());
    }

    @Override
    @Transactional
    public NowcoderContestResponse createContest(Long periodId, NowcoderContestCreateRequest request) {
        ensureEditablePeriod(periodId);
        if (request.paperId() != null && contestRepository.findByPeriodIdAndPaperId(periodId, request.paperId()).isPresent()) {
            throw new BusinessException(ErrorCode.NOWCODER_ALREADY_EXISTS);
        }
        NowcoderContestEntity contest = new NowcoderContestEntity();
        contest.setPeriodId(periodId);
        contest.setPaperId(request.paperId());
        contest.setName(request.name().trim());
        contest.setContestDate(request.contestDate());
        contest.setParticipantCount(request.participantCount());
        contest.setSourceUrl(blankToNull(request.sourceUrl()));
        NowcoderContestEntity saved = contestRepository.save(contest);
        auditLogService.record("NOWCODER_CONTEST_CREATE", "nowcoder", String.valueOf(saved.getId()), null, toResponse(saved));
        return toResponse(saved);
    }

    @Override
    @Transactional
    public NowcoderContestResponse updateContest(Long id, NowcoderContestUpdateRequest request) {
        NowcoderContestEntity contest = findContest(id);
        ensureEditablePeriod(contest.getPeriodId());
        if (request.paperId() != null) {
            contestRepository.findByPeriodIdAndPaperId(contest.getPeriodId(), request.paperId())
                    .filter(existing -> !Objects.equals(existing.getId(), contest.getId()))
                    .ifPresent(existing -> {
                        throw new BusinessException(ErrorCode.NOWCODER_ALREADY_EXISTS);
                    });
        }
        NowcoderContestResponse before = toResponse(contest);
        contest.setPaperId(request.paperId());
        contest.setName(request.name().trim());
        contest.setContestDate(request.contestDate());
        contest.setParticipantCount(request.participantCount());
        contest.setSourceUrl(blankToNull(request.sourceUrl()));
        NowcoderContestEntity saved = contestRepository.save(contest);
        auditLogService.record("NOWCODER_CONTEST_UPDATE", "nowcoder", String.valueOf(saved.getId()), before, toResponse(saved));
        return toResponse(saved);
    }

    @Override
    @Transactional
    public void deleteContest(Long id) {
        NowcoderContestEntity contest = findContest(id);
        ensureEditablePeriod(contest.getPeriodId());
        List<NowcoderScoreEntity> scores = scoreRepository.findByContestIdOrderByRankAscIdAsc(id);
        scoreRepository.deleteAll(scores);
        contestRepository.delete(contest);
        auditLogService.record("NOWCODER_CONTEST_DELETE", "nowcoder", String.valueOf(id), null, null);
    }

    @Override
    @Transactional(readOnly = true)
    public ApiPageResponse<NowcoderScoreResponse> listScores(Long contestId, NowcoderScoreQueryRequest request) {
        findContest(contestId);
        Pageable pageable = PageRequest.of(request.page(), request.size(), Sort.by(Sort.Direction.ASC, "rank").and(Sort.by("studentId")));
        var page = scoreRepository.findAll((root, query, cb) -> cb.equal(root.get("contestId"), contestId), pageable);
        return new ApiPageResponse<>(page.getContent().stream().map(this::toResponse).toList(),
                page.getNumber(), page.getSize(), page.getTotalElements(), page.getTotalPages());
    }

    @Override
    @Transactional
    public NowcoderScoreResponse createScore(Long contestId, NowcoderScoreCreateRequest request) {
        NowcoderContestEntity contest = findContest(contestId);
        ensureEditablePeriod(contest.getPeriodId());
        ensureStudentExists(request.studentId());
        if (scoreRepository.existsByContestIdAndStudentId(contestId, request.studentId())) {
            throw new BusinessException(ErrorCode.NOWCODER_ALREADY_EXISTS);
        }
        NowcoderScoreEntity entity = new NowcoderScoreEntity();
        apply(entity, contestId, request);
        NowcoderScoreEntity saved = scoreRepository.save(entity);
        auditLogService.record("NOWCODER_SCORE_CREATE", "nowcoder", String.valueOf(saved.getId()), null, toResponse(saved));
        return toResponse(saved);
    }

    @Override
    @Transactional
    public NowcoderScoreResponse updateScore(Long id, NowcoderScoreUpdateRequest request) {
        NowcoderScoreEntity entity = findScore(id);
        NowcoderContestEntity contest = findContest(entity.getContestId());
        ensureEditablePeriod(contest.getPeriodId());
        ensureStudentExists(request.studentId());
        if (Boolean.TRUE.equals(entity.getManualOverride())
                && !Boolean.TRUE.equals(request.manualOverride())
                && request.source() != PlatformDataSourceType.MANUAL) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, "人工覆盖数据不能被静默覆盖");
        }
        if (!Objects.equals(entity.getStudentId(), request.studentId())
                && scoreRepository.existsByContestIdAndStudentId(entity.getContestId(), request.studentId())) {
            throw new BusinessException(ErrorCode.NOWCODER_ALREADY_EXISTS);
        }
        NowcoderScoreResponse before = toResponse(entity);
        apply(entity, entity.getContestId(), request);
        NowcoderScoreEntity saved = scoreRepository.save(entity);
        auditLogService.record("NOWCODER_SCORE_UPDATE", "nowcoder", String.valueOf(saved.getId()), before, toResponse(saved));
        return toResponse(saved);
    }

    @Override
    @Transactional
    public void deleteScore(Long id) {
        NowcoderScoreEntity entity = findScore(id);
        ensureEditablePeriod(findContest(entity.getContestId()).getPeriodId());
        auditLogService.record("NOWCODER_SCORE_DELETE", "nowcoder", String.valueOf(id), toResponse(entity), null);
        scoreRepository.delete(entity);
    }

    private void apply(NowcoderScoreEntity entity, Long contestId, NowcoderScoreCreateRequest request) {
        entity.setContestId(contestId);
        entity.setStudentId(request.studentId());
        entity.setRank(request.rank());
        entity.setSolvedCount(request.solvedCount());
        entity.setSource(request.source());
        entity.setManualOverride(Boolean.TRUE.equals(request.manualOverride()) || request.source() == PlatformDataSourceType.MANUAL);
        entity.setRawData(request.rawData());
        entity.setOverrideReason(request.overrideReason());
        entity.setUpdatedBy(request.updatedBy());
        entity.setRemark(request.remark());
    }

    private void apply(NowcoderScoreEntity entity, Long contestId, NowcoderScoreUpdateRequest request) {
        entity.setContestId(contestId);
        entity.setStudentId(request.studentId());
        entity.setRank(request.rank());
        entity.setSolvedCount(request.solvedCount());
        entity.setSource(request.source());
        entity.setManualOverride(Boolean.TRUE.equals(request.manualOverride()) || request.source() == PlatformDataSourceType.MANUAL);
        entity.setRawData(request.rawData());
        entity.setOverrideReason(request.overrideReason());
        entity.setUpdatedBy(request.updatedBy());
        entity.setRemark(request.remark());
    }

    private NowcoderContestEntity findContest(Long id) {
        return contestRepository.findById(id).orElseThrow(() -> new BusinessException(ErrorCode.NOWCODER_NOT_FOUND));
    }

    private NowcoderScoreEntity findScore(Long id) {
        return scoreRepository.findById(id).orElseThrow(() -> new BusinessException(ErrorCode.NOWCODER_NOT_FOUND));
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

    private Specification<NowcoderContestEntity> periodSpec(Long periodId) {
        return (root, query, cb) -> cb.equal(root.get("periodId"), periodId);
    }

    private Specification<NowcoderContestEntity> keywordSpec(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return (root, query, cb) -> cb.conjunction();
        }
        String pattern = "%" + keyword.trim().toLowerCase() + "%";
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.like(cb.lower(root.get("name")), pattern));
            if (keyword.matches("\\d+")) {
                predicates.add(cb.equal(root.get("paperId"), Long.valueOf(keyword)));
            }
            return cb.or(predicates.toArray(Predicate[]::new));
        };
    }

    private NowcoderContestResponse toResponse(NowcoderContestEntity entity) {
        return new NowcoderContestResponse(entity.getId(), entity.getPeriodId(), entity.getPaperId(), entity.getName(), entity.getContestDate(),
                entity.getParticipantCount(), entity.getSourceUrl(), entity.getCreatedAt(), entity.getUpdatedAt());
    }

    private NowcoderScoreResponse toResponse(NowcoderScoreEntity entity) {
        return new NowcoderScoreResponse(entity.getId(), entity.getContestId(), entity.getStudentId(), entity.getRank(),
                entity.getSolvedCount(), entity.getSource(), entity.getManualOverride(), entity.getRawData(),
                entity.getOverrideReason(), entity.getUpdatedBy(), entity.getRemark(), entity.getCreatedAt(), entity.getUpdatedAt());
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
