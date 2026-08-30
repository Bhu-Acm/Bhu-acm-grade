package com.acmgrade.web.scoring;

import com.acmgrade.common.api.ApiPageResponse;
import com.acmgrade.common.exception.BusinessException;
import com.acmgrade.common.exception.ErrorCode;
import com.acmgrade.common.util.BigDecimalUtils;
import com.acmgrade.domain.shared.enums.AggregationStrategy;
import com.acmgrade.domain.shared.enums.MissingDataPolicy;
import com.acmgrade.domain.shared.enums.ScoreSnapshotStatus;
import com.acmgrade.domain.shared.enums.ScoringRuleStatus;
import com.acmgrade.infra.persistence.entity.AttendanceRecordEntity;
import com.acmgrade.infra.persistence.entity.CodeforcesRecordEntity;
import com.acmgrade.infra.persistence.entity.NowcoderContestEntity;
import com.acmgrade.infra.persistence.entity.NowcoderScoreEntity;
import com.acmgrade.infra.persistence.entity.ScoreSnapshotEntity;
import com.acmgrade.infra.persistence.entity.ScoringRuleVersionEntity;
import com.acmgrade.infra.persistence.entity.StudentEntity;
import com.acmgrade.infra.persistence.repository.AttendanceRecordRepository;
import com.acmgrade.infra.persistence.repository.CodeforcesRecordRepository;
import com.acmgrade.infra.persistence.repository.ExamPeriodRepository;
import com.acmgrade.infra.persistence.repository.NowcoderContestRepository;
import com.acmgrade.infra.persistence.repository.NowcoderScoreRepository;
import com.acmgrade.infra.persistence.repository.ScoreSnapshotRepository;
import com.acmgrade.infra.persistence.repository.ScoringRuleVersionRepository;
import com.acmgrade.infra.persistence.repository.StudentRepository;
import com.acmgrade.web.scoring.dto.ScoreCalculationResponse;
import com.acmgrade.web.scoring.dto.ScoreSnapshotResponse;
import com.acmgrade.web.scoring.dto.ScoreTrendPoint;
import com.acmgrade.web.scoring.model.AttendanceScoreConfig;
import com.acmgrade.web.scoring.model.CodeforcesScoreConfig;
import com.acmgrade.web.scoring.model.LevelBandConfig;
import com.acmgrade.web.scoring.model.NowcoderScoreConfig;
import com.acmgrade.web.scoring.model.WeightConfig;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ScoreSnapshotServiceImpl implements ScoreSnapshotService {

    private final ScoreSnapshotRepository snapshotRepository;
    private final ScoringRuleVersionRepository ruleVersionRepository;
    private final StudentRepository studentRepository;
    private final ExamPeriodRepository examPeriodRepository;
    private final AttendanceRecordRepository attendanceRecordRepository;
    private final NowcoderContestRepository nowcoderContestRepository;
    private final NowcoderScoreRepository nowcoderScoreRepository;
    private final CodeforcesRecordRepository codeforcesRecordRepository;
    private final ScoreConfigMapper configMapper;
    private final ScoreEngineService scoreEngineService;
    private final ObjectMapper objectMapper;
    private final Clock clock;

    public ScoreSnapshotServiceImpl(ScoreSnapshotRepository snapshotRepository,
                                    ScoringRuleVersionRepository ruleVersionRepository,
                                    StudentRepository studentRepository,
                                    ExamPeriodRepository examPeriodRepository,
                                    AttendanceRecordRepository attendanceRecordRepository,
                                    NowcoderContestRepository nowcoderContestRepository,
                                    NowcoderScoreRepository nowcoderScoreRepository,
                                    CodeforcesRecordRepository codeforcesRecordRepository,
                                    ScoreConfigMapper configMapper,
                                    ScoreEngineService scoreEngineService,
                                    ObjectMapper objectMapper,
                                    Clock clock) {
        this.snapshotRepository = snapshotRepository;
        this.ruleVersionRepository = ruleVersionRepository;
        this.studentRepository = studentRepository;
        this.examPeriodRepository = examPeriodRepository;
        this.attendanceRecordRepository = attendanceRecordRepository;
        this.nowcoderContestRepository = nowcoderContestRepository;
        this.nowcoderScoreRepository = nowcoderScoreRepository;
        this.codeforcesRecordRepository = codeforcesRecordRepository;
        this.configMapper = configMapper;
        this.scoreEngineService = scoreEngineService;
        this.objectMapper = objectMapper;
        this.clock = clock;
    }

    @Override
    @Transactional
    public ScoreCalculationResponse calculate(Long periodId, Long ruleVersionId) {
        ScoringRuleVersionEntity rule = resolveRule(ruleVersionId);
        return calculateInternal(periodId, rule, true);
    }

    @Override
    @Transactional(readOnly = true)
    public ScoreCalculationResponse preview(Long periodId, ScoringRuleVersionEntity rule) {
        return calculateInternal(periodId, rule, false);
    }

    @Override
    @Transactional(readOnly = true)
    public ApiPageResponse<ScoreSnapshotResponse> list(Long periodId) {
        ensurePeriodExists(periodId);
        List<ScoreSnapshotEntity> entities = snapshotRepository.findByPeriodIdOrderByRankAscStudentIdAsc(periodId);
        List<ScoreSnapshotResponse> responses = entities.stream().map(this::toResponse).toList();
        return new ApiPageResponse<>(responses, 0, responses.size(), responses.size(), 1);
    }

    @Override
    @Transactional(readOnly = true)
    public ScoreSnapshotResponse get(Long periodId, Long studentId) {
        ensurePeriodExists(periodId);
        return snapshotRepository.findByPeriodIdAndStudentIdAndRuleVersionId(periodId, studentId, resolveRule(null).getId())
                .map(this::toResponse)
                .orElseThrow(() -> new BusinessException(ErrorCode.SCORE_SNAPSHOT_NOT_FOUND));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ScoreTrendPoint> trend(Long periodId, Long studentId) {
        ensurePeriodExists(periodId);
        List<ScoreSnapshotEntity> entities = snapshotRepository.findByPeriodIdOrderByRankAscStudentIdAsc(periodId).stream()
                .filter(snapshot -> Objects.equals(snapshot.getStudentId(), studentId))
                .sorted(Comparator.comparing(ScoreSnapshotEntity::getCalculatedAt))
                .toList();
        return entities.stream()
                .map(snapshot -> new ScoreTrendPoint(snapshot.getCalculatedAt(), snapshot.getTotalScore(), snapshot.getLevel(), snapshot.getRank()))
                .toList();
    }

    private ScoreCalculationResponse calculateInternal(Long periodId, ScoringRuleVersionEntity rule, boolean persist) {
        ensurePeriodExists(periodId);
        List<StudentEntity> students = studentRepository.findAll(Sort.by(Sort.Direction.ASC, "studentNo")).stream()
                .filter(student -> student.getStatus() == com.acmgrade.domain.shared.enums.StudentStatus.ACTIVE)
                .toList();

        WeightConfig weights = configMapper.readWeightConfig(rule.getWeights());
        AttendanceScoreConfig attendanceConfig = configMapper.readAttendanceConfig(rule.getAttendanceConfig());
        NowcoderScoreConfig nowcoderConfig = configMapper.readNowcoderConfig(rule.getNowcoderConfig());
        CodeforcesScoreConfig codeforcesConfig = configMapper.readCodeforcesConfig(rule.getCodeforcesConfig());
        List<LevelBandConfig> levelBands = configMapper.readLevelBands(rule.getLevels());
        MissingDataPolicy missingDataPolicy = rule.getMissingDataPolicy();

        Map<Long, AttendanceRecordEntity> attendanceMap = attendanceRecordRepository.findAll((root, query, cb) -> cb.equal(root.get("periodId"), periodId))
                .stream().collect(Collectors.toMap(AttendanceRecordEntity::getStudentId, Function.identity(), (a, b) -> a));
        List<NowcoderContestEntity> contests = nowcoderContestRepository.findByPeriodIdOrderByContestDateDescIdDesc(periodId);
        List<Long> contestIds = contests.stream().map(NowcoderContestEntity::getId).toList();
        Map<Long, List<NowcoderScoreEntity>> nowcoderScoresByStudent = new HashMap<>();
        if (!contestIds.isEmpty()) {
            for (StudentEntity student : students) {
                nowcoderScoresByStudent.put(student.getId(),
                        nowcoderScoreRepository.findByContestIdInAndStudentIdOrderByUpdatedAtDescIdDesc(contestIds, student.getId()));
            }
        }
        Map<Long, CodeforcesRecordEntity> codeforcesMap = codeforcesRecordRepository.findByPeriodIdOrderByStudentIdAsc(periodId).stream()
                .collect(Collectors.toMap(CodeforcesRecordEntity::getStudentId, Function.identity(), (a, b) -> a));

        List<CalculatedRow> rows = new ArrayList<>();
        for (StudentEntity student : students) {
            AttendanceRecordEntity attendance = attendanceMap.get(student.getId());
            List<String> missingFields = new ArrayList<>();

            BigDecimal attendanceScore = null;
            if (attendance == null) {
                missingFields.add("attendance");
                attendanceScore = missingDataPolicy == MissingDataPolicy.ZERO ? BigDecimal.ZERO : null;
            } else {
                attendanceScore = scoreEngineService.calculateAttendanceScore(
                        attendance.getRequiredCount(),
                        attendance.getPresentCount(),
                        attendance.getLateCount(),
                        attendance.getAbsentCount(),
                        attendanceConfig);
            }

            List<BigDecimal> contestScores = new ArrayList<>();
            for (NowcoderContestEntity contest : contests) {
                nowcoderScoreRepository.findByContestIdAndStudentId(contest.getId(), student.getId())
                        .ifPresentOrElse(score -> {
                            if (score.getRank() != null && contest.getParticipantCount() != null) {
                                contestScores.add(scoreEngineService.calculateNowcoderContestScore(contest.getParticipantCount(), score.getRank()));
                            }
                        }, () -> {});
            }
            BigDecimal nowcoderScore = null;
            if (contestScores.isEmpty()) {
                missingFields.add("nowcoder");
                nowcoderScore = missingDataPolicy == MissingDataPolicy.ZERO ? BigDecimal.ZERO : null;
            } else {
                nowcoderScore = scoreEngineService.aggregateNowcoderScore(contestScores, nowcoderConfig);
            }

            CodeforcesRecordEntity codeforces = codeforcesMap.get(student.getId());
            BigDecimal codeforcesScore = null;
            if (codeforces == null) {
                missingFields.add("codeforces");
                codeforcesScore = missingDataPolicy == MissingDataPolicy.ZERO ? BigDecimal.ZERO : null;
            } else {
                Map<String, Integer> difficultyStats = parseDifficultyStats(codeforces.getDifficultyStats());
                codeforcesScore = scoreEngineService.calculateCodeforcesScore(codeforces.getTotalSolved(), difficultyStats, codeforcesConfig);
            }

            ScoreSnapshotStatus status = missingFields.isEmpty() ? ScoreSnapshotStatus.COMPLETE : ScoreSnapshotStatus.INCOMPLETE;
            BigDecimal totalScore = status == ScoreSnapshotStatus.COMPLETE || missingDataPolicy == MissingDataPolicy.ZERO
                    ? scoreEngineService.calculateTotalScore(attendanceScore, nowcoderScore, codeforcesScore, weights)
                    : null;
            String level = totalScore == null ? null : scoreEngineService.resolveLevel(totalScore, levelBands);
            rows.add(new CalculatedRow(student, attendanceScore, nowcoderScore, codeforcesScore, totalScore, level, status, missingFields));
        }

        assignRanks(rows);
        List<ScoreSnapshotEntity> saved = new ArrayList<>();
        for (CalculatedRow row : rows) {
            ScoreSnapshotEntity entity = snapshotRepository
                    .findByPeriodIdAndStudentIdAndRuleVersionId(periodId, row.student().getId(), rule.getId())
                    .orElseGet(ScoreSnapshotEntity::new);
            entity.setPeriodId(periodId);
            entity.setStudentId(row.student().getId());
            entity.setRuleVersionId(rule.getId());
            entity.setAttendanceScore(row.attendanceScore());
            entity.setNowcoderScore(row.nowcoderScore());
            entity.setCodeforcesScore(row.codeforcesScore());
            entity.setTotalScore(row.totalScore());
            entity.setLevel(row.level());
            entity.setRank(row.rank());
            entity.setStatus(row.status());
            entity.setDetails(writeDetails(row));
            entity.setCalculatedAt(Instant.now(clock));
            if (persist) {
                saved.add(snapshotRepository.save(entity));
            } else {
                saved.add(entity);
            }
        }
        return new ScoreCalculationResponse(periodId, rule.getId(), saved.size(), saved.stream().map(this::toResponse).toList());
    }

    private void assignRanks(List<CalculatedRow> rows) {
        List<CalculatedRow> completed = rows.stream()
                .filter(row -> row.totalScore() != null)
                .sorted((a, b) -> compareRows(a, b))
                .toList();
        int rank = 1;
        int index = 0;
        while (index < completed.size()) {
            int end = index + 1;
            while (end < completed.size() && compareRows(completed.get(index), completed.get(end)) == 0) {
                end++;
            }
            for (int i = index; i < end; i++) {
                completed.get(i).setRank(rank);
            }
            rank += (end - index);
            index = end;
        }
        Map<Long, Integer> rankMap = completed.stream().collect(Collectors.toMap(row -> row.student().getId(), CalculatedRow::rank));
        for (CalculatedRow row : rows) {
            row.setRank(rankMap.get(row.student().getId()));
        }
    }

    private int compareRows(CalculatedRow a, CalculatedRow b) {
        int total = b.totalScore().compareTo(a.totalScore());
        if (total != 0) {
            return total;
        }
        int codeforces = compareNullableBigDecimal(b.codeforcesScore(), a.codeforcesScore());
        if (codeforces != 0) {
            return codeforces;
        }
        int nowcoder = compareNullableBigDecimal(b.nowcoderScore(), a.nowcoderScore());
        if (nowcoder != 0) {
            return nowcoder;
        }
        int attendance = compareNullableBigDecimal(b.attendanceScore(), a.attendanceScore());
        if (attendance != 0) {
            return attendance;
        }
        return a.student().getStudentNo().compareTo(b.student().getStudentNo());
    }

    private int compareNullableBigDecimal(BigDecimal left, BigDecimal right) {
        BigDecimal l = left == null ? BigDecimal.ZERO : left;
        BigDecimal r = right == null ? BigDecimal.ZERO : right;
        return l.compareTo(r);
    }

    private String writeDetails(CalculatedRow row) {
        try {
            Map<String, Object> details = new LinkedHashMap<>();
            details.put("attendanceScore", row.attendanceScore());
            details.put("nowcoderScore", row.nowcoderScore());
            details.put("codeforcesScore", row.codeforcesScore());
            details.put("totalScore", row.totalScore());
            details.put("level", row.level());
            details.put("missingFields", row.missingFields());
            return objectMapper.writeValueAsString(details);
        } catch (Exception e) {
            return "{\"error\":\"detail serialization failed\"}";
        }
    }

    private Map<String, Integer> parseDifficultyStats(String json) {
        if (json == null || json.isBlank()) {
            return Map.of();
        }
        try {
            return objectMapper.readValue(json, objectMapper.getTypeFactory().constructMapType(Map.class, String.class, Integer.class));
        } catch (Exception e) {
            return Map.of();
        }
    }

    private ScoringRuleVersionEntity resolveRule(Long ruleVersionId) {
        if (ruleVersionId != null) {
            return ruleVersionRepository.findById(ruleVersionId).orElseThrow(() -> new BusinessException(ErrorCode.SCORING_RULE_NOT_FOUND));
        }
        return ruleVersionRepository.findFirstByStatusOrderByPublishedAtDescIdDesc(ScoringRuleStatus.PUBLISHED)
                .orElseGet(() -> ruleVersionRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt")).stream()
                        .findFirst()
                        .orElseThrow(() -> new BusinessException(ErrorCode.SCORING_RULE_NOT_FOUND)));
    }

    private void ensurePeriodExists(Long periodId) {
        if (examPeriodRepository.findById(periodId).isEmpty()) {
            throw new BusinessException(ErrorCode.PERIOD_NOT_FOUND);
        }
    }

    private ScoreSnapshotResponse toResponse(ScoreSnapshotEntity entity) {
        return new ScoreSnapshotResponse(
                entity.getId(),
                entity.getPeriodId(),
                entity.getStudentId(),
                entity.getRuleVersionId(),
                entity.getAttendanceScore(),
                entity.getNowcoderScore(),
                entity.getCodeforcesScore(),
                entity.getTotalScore(),
                entity.getLevel(),
                entity.getRank(),
                entity.getStatus(),
                entity.getDetails(),
                entity.getCalculatedAt());
    }

    private static class CalculatedRow {
        private final StudentEntity student;
        private final BigDecimal attendanceScore;
        private final BigDecimal nowcoderScore;
        private final BigDecimal codeforcesScore;
        private final BigDecimal totalScore;
        private final String level;
        private final ScoreSnapshotStatus status;
        private final List<String> missingFields;
        private Integer rank;

        private CalculatedRow(StudentEntity student,
                              BigDecimal attendanceScore,
                              BigDecimal nowcoderScore,
                              BigDecimal codeforcesScore,
                              BigDecimal totalScore,
                              String level,
                              ScoreSnapshotStatus status,
                              List<String> missingFields) {
            this.student = student;
            this.attendanceScore = attendanceScore;
            this.nowcoderScore = nowcoderScore;
            this.codeforcesScore = codeforcesScore;
            this.totalScore = totalScore;
            this.level = level;
            this.status = status;
            this.missingFields = missingFields;
        }

        private StudentEntity student() {
            return student;
        }

        private BigDecimal attendanceScore() {
            return attendanceScore;
        }

        private BigDecimal nowcoderScore() {
            return nowcoderScore;
        }

        private BigDecimal codeforcesScore() {
            return codeforcesScore;
        }

        private BigDecimal totalScore() {
            return totalScore;
        }

        private String level() {
            return level;
        }

        private ScoreSnapshotStatus status() {
            return status;
        }

        private List<String> missingFields() {
            return missingFields;
        }

        private Integer rank() {
            return rank;
        }

        private void setRank(Integer rank) {
            this.rank = rank;
        }
    }
}
