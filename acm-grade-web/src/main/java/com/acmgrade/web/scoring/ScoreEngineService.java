package com.acmgrade.web.scoring;

import com.acmgrade.common.util.BigDecimalUtils;
import com.acmgrade.web.scoring.model.AttendanceScoreConfig;
import com.acmgrade.web.scoring.model.CodeforcesScoreConfig;
import com.acmgrade.web.scoring.model.DifficultyBandConfig;
import com.acmgrade.web.scoring.model.LevelBandConfig;
import com.acmgrade.web.scoring.model.NowcoderScoreConfig;
import com.acmgrade.web.scoring.model.WeightConfig;
import com.acmgrade.domain.shared.enums.AggregationStrategy;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.springframework.stereotype.Service;

@Service
public class ScoreEngineService {

    public BigDecimal calculateAttendanceScore(BigDecimal requiredCount,
                                               BigDecimal presentCount,
                                               BigDecimal lateCount,
                                               BigDecimal absentCount,
                                               AttendanceScoreConfig config) {
        if (requiredCount == null || requiredCount.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimalUtils.scale(config.zeroRequiredScore());
        }
        BigDecimal attendanceRate = presentCount.add(lateCount)
                .multiply(BigDecimalUtils.ONE_HUNDRED)
                .divide(requiredCount, 6, RoundingMode.HALF_UP);
        BigDecimal score = attendanceRate
                .subtract(lateCount.multiply(config.lateDeduction()))
                .subtract(absentCount.multiply(config.absentDeduction()));
        return BigDecimalUtils.scale(BigDecimalUtils.clamp(score, BigDecimal.ZERO, BigDecimalUtils.ONE_HUNDRED));
    }

    public BigDecimal calculateNowcoderContestScore(int participantCount, int rank) {
        if (participantCount <= 0 || rank <= 0) {
            return BigDecimal.ZERO;
        }
        BigDecimal score = BigDecimal.valueOf(participantCount - rank + 1L)
                .multiply(BigDecimalUtils.ONE_HUNDRED)
                .divide(BigDecimal.valueOf(participantCount), 6, RoundingMode.HALF_UP);
        return BigDecimalUtils.scale(BigDecimalUtils.clamp(score, BigDecimal.ZERO, BigDecimalUtils.ONE_HUNDRED));
    }

    public BigDecimal aggregateNowcoderScore(List<BigDecimal> contestScores, NowcoderScoreConfig config) {
        if (contestScores == null || contestScores.isEmpty()) {
            return BigDecimal.ZERO;
        }
        List<BigDecimal> ordered = contestScores.stream()
                .filter(Objects::nonNull)
                .map(BigDecimalUtils::scale)
                .toList();
        if (ordered.isEmpty()) {
            return BigDecimal.ZERO;
        }
        AggregationStrategy strategy = config == null || config.aggregationStrategy() == null
                ? AggregationStrategy.AVERAGE
                : config.aggregationStrategy();
        return switch (strategy) {
            case AVERAGE -> average(ordered);
            case BEST -> ordered.stream().max(Comparator.naturalOrder()).orElse(BigDecimal.ZERO);
            case RECENT_N -> average(ordered.subList(0, Math.min(ordered.size(), Math.max(1, config.recentN() == null ? 1 : config.recentN()))));
        };
    }

    public BigDecimal calculateCodeforcesScore(Integer totalSolved,
                                               Map<String, Integer> difficultyStats,
                                               CodeforcesScoreConfig config) {
        int solved = totalSolved == null ? 0 : Math.max(0, totalSolved);
        int target = config.targetProblems() == null || config.targetProblems() <= 0 ? 100 : config.targetProblems();
        BigDecimal quantityScore = BigDecimal.valueOf(solved)
                .multiply(BigDecimalUtils.ONE_HUNDRED)
                .divide(BigDecimal.valueOf(target), 6, RoundingMode.HALF_UP);
        quantityScore = BigDecimalUtils.clamp(quantityScore, BigDecimal.ZERO, BigDecimalUtils.ONE_HUNDRED);

        BigDecimal weightedDifficulty = BigDecimal.ZERO;
        BigDecimal totalCount = BigDecimal.ZERO;
        for (DifficultyBandConfig band : config.difficultyBands()) {
            int count = difficultyStats == null ? 0 : difficultyStats.getOrDefault(band.label(), 0);
            if (count > 0) {
                weightedDifficulty = weightedDifficulty.add(BigDecimal.valueOf(count).multiply(band.coefficient()));
                totalCount = totalCount.add(BigDecimal.valueOf(count));
            }
        }
        BigDecimal difficultyScore = totalCount.compareTo(BigDecimal.ZERO) == 0
                ? BigDecimal.ZERO
                : weightedDifficulty.divide(totalCount, 6, RoundingMode.HALF_UP).multiply(BigDecimalUtils.ONE_HUNDRED);
        difficultyScore = BigDecimalUtils.clamp(difficultyScore, BigDecimal.ZERO, BigDecimalUtils.ONE_HUNDRED);

        BigDecimal quantityWeight = config.quantityWeight() == null ? new BigDecimal("0.6") : config.quantityWeight();
        BigDecimal difficultyWeight = config.difficultyWeight() == null ? new BigDecimal("0.4") : config.difficultyWeight();
        BigDecimal score = quantityScore.multiply(quantityWeight).add(difficultyScore.multiply(difficultyWeight));
        return BigDecimalUtils.scale(BigDecimalUtils.clamp(score, BigDecimal.ZERO, BigDecimalUtils.ONE_HUNDRED));
    }

    public BigDecimal calculateTotalScore(BigDecimal attendanceScore,
                                          BigDecimal nowcoderScore,
                                          BigDecimal codeforcesScore,
                                          WeightConfig weights) {
        BigDecimal attendanceWeight = weights.attendanceWeight();
        BigDecimal nowcoderWeight = weights.nowcoderWeight();
        BigDecimal codeforcesWeight = weights.codeforcesWeight();
        BigDecimal score = safe(attendanceScore).multiply(attendanceWeight)
                .add(safe(nowcoderScore).multiply(nowcoderWeight))
                .add(safe(codeforcesScore).multiply(codeforcesWeight));
        return BigDecimalUtils.scale(BigDecimalUtils.clamp(score, BigDecimal.ZERO, BigDecimalUtils.ONE_HUNDRED));
    }

    public String resolveLevel(BigDecimal totalScore, List<LevelBandConfig> levels) {
        BigDecimal score = totalScore == null ? BigDecimal.ZERO : totalScore;
        return levels.stream()
                .filter(level -> score.compareTo(level.minScore()) >= 0 && score.compareTo(level.maxScore()) <= 0)
                .findFirst()
                .map(LevelBandConfig::level)
                .orElse("D");
    }

    private BigDecimal average(List<BigDecimal> values) {
        if (values.isEmpty()) {
            return BigDecimal.ZERO;
        }
        BigDecimal sum = values.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        return BigDecimalUtils.scale(sum.divide(BigDecimal.valueOf(values.size()), 6, RoundingMode.HALF_UP));
    }

    private BigDecimal safe(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }
}
