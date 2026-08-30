package com.acmgrade.web.scoring;

import com.acmgrade.domain.shared.enums.AggregationStrategy;
import com.acmgrade.web.scoring.model.AttendanceScoreConfig;
import com.acmgrade.web.scoring.model.CodeforcesScoreConfig;
import com.acmgrade.web.scoring.model.DifficultyBandConfig;
import com.acmgrade.web.scoring.model.LevelBandConfig;
import com.acmgrade.web.scoring.model.NowcoderScoreConfig;
import com.acmgrade.web.scoring.model.WeightConfig;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ScoreEngineServiceTest {

    private final ScoreEngineService service = new ScoreEngineService();

    @Test
    void shouldCalculateAttendanceNowcoderCodeforcesAndTotalScores() {
        BigDecimal attendance = service.calculateAttendanceScore(
                BigDecimal.TEN,
                new BigDecimal("8"),
                BigDecimal.ONE,
                BigDecimal.ZERO,
                new AttendanceScoreConfig(new BigDecimal("2"), new BigDecimal("10"), new BigDecimal("100")));
        assertThat(attendance).isEqualByComparingTo("88.00");

        BigDecimal contest1 = service.calculateNowcoderContestScore(100, 1);
        BigDecimal contest2 = service.calculateNowcoderContestScore(100, 20);
        assertThat(contest1).isEqualByComparingTo("100.00");
        assertThat(contest2).isEqualByComparingTo("81.00");

        BigDecimal nowcoder = service.aggregateNowcoderScore(
                List.of(contest1, contest2, new BigDecimal("70")),
                new NowcoderScoreConfig(AggregationStrategy.RECENT_N, 2));
        assertThat(nowcoder).isEqualByComparingTo("90.50");

        BigDecimal codeforces = service.calculateCodeforcesScore(
                50,
                java.util.Map.of("800-1000", 2, "1100-1300", 1, "1400-1600", 0, "1700+", 0),
                new CodeforcesScoreConfig(100, new BigDecimal("0.6"), new BigDecimal("0.4"),
                        List.of(
                                new DifficultyBandConfig("800-1000", 800, 1000, new BigDecimal("0.2")),
                                new DifficultyBandConfig("1100-1300", 1100, 1300, new BigDecimal("0.4")),
                                new DifficultyBandConfig("1400-1600", 1400, 1600, new BigDecimal("0.7")),
                                new DifficultyBandConfig("1700+", 1700, 10000, BigDecimal.ONE))));
        assertThat(codeforces).isBetween(new BigDecimal("0.00"), new BigDecimal("100.00"));

        BigDecimal total = service.calculateTotalScore(
                attendance,
                nowcoder,
                codeforces,
                new WeightConfig(new BigDecimal("0.2"), new BigDecimal("0.4"), new BigDecimal("0.4")));
        assertThat(total).isBetween(new BigDecimal("0.00"), new BigDecimal("100.00"));

        String level = service.resolveLevel(total, List.of(
                new LevelBandConfig("S", new BigDecimal("90"), new BigDecimal("100")),
                new LevelBandConfig("A", new BigDecimal("80"), new BigDecimal("90")),
                new LevelBandConfig("B", new BigDecimal("70"), new BigDecimal("80")),
                new LevelBandConfig("C", new BigDecimal("60"), new BigDecimal("70")),
                new LevelBandConfig("D", BigDecimal.ZERO, new BigDecimal("60"))));
        assertThat(level).isIn("S", "A", "B", "C", "D");
    }
}
