package com.acmgrade.infra.persistence.service;

import com.acmgrade.domain.shared.enums.MissingDataPolicy;
import com.acmgrade.domain.shared.enums.ScoringRuleStatus;
import com.acmgrade.infra.persistence.entity.ScoringRuleVersionEntity;
import com.acmgrade.infra.persistence.repository.ScoringRuleVersionRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class ScoringRuleVersionInitializer implements ApplicationRunner {

    private final ScoringRuleVersionRepository repository;
    private final ObjectMapper objectMapper;
    private final Clock clock;

    public ScoringRuleVersionInitializer(ScoringRuleVersionRepository repository, ObjectMapper objectMapper, Clock clock) {
        this.repository = repository;
        this.objectMapper = objectMapper;
        this.clock = clock;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) throws Exception {
        if (repository.count() > 0) {
            return;
        }
        ScoringRuleVersionEntity entity = new ScoringRuleVersionEntity();
        entity.setVersion("v1-default");
        entity.setName("Default Rule");
        entity.setStatus(ScoringRuleStatus.PUBLISHED);
        entity.setWeights(objectMapper.writeValueAsString(Map.of(
                "attendanceWeight", new BigDecimal("0.2"),
                "nowcoderWeight", new BigDecimal("0.4"),
                "codeforcesWeight", new BigDecimal("0.4"))));
        entity.setAttendanceConfig(objectMapper.writeValueAsString(Map.of(
                "lateDeduction", new BigDecimal("2"),
                "absentDeduction", new BigDecimal("10"),
                "zeroRequiredScore", new BigDecimal("100"))));
        entity.setNowcoderConfig(objectMapper.writeValueAsString(Map.of(
                "aggregationStrategy", "AVERAGE",
                "recentN", 3)));
        entity.setCodeforcesConfig(objectMapper.writeValueAsString(Map.of(
                "targetProblems", 100,
                "quantityWeight", new BigDecimal("0.6"),
                "difficultyWeight", new BigDecimal("0.4"),
                "difficultyBands", List.of(
                        Map.of("label", "800-1000", "minRating", 800, "maxRating", 1000, "coefficient", new BigDecimal("0.2")),
                        Map.of("label", "1100-1300", "minRating", 1100, "maxRating", 1300, "coefficient", new BigDecimal("0.4")),
                        Map.of("label", "1400-1600", "minRating", 1400, "maxRating", 1600, "coefficient", new BigDecimal("0.7")),
                        Map.of("label", "1700+", "minRating", 1700, "maxRating", 10000, "coefficient", BigDecimal.ONE)))));
        entity.setLevels(objectMapper.writeValueAsString(List.of(
                Map.of("level", "S", "minScore", new BigDecimal("90"), "maxScore", new BigDecimal("100")),
                Map.of("level", "A", "minScore", new BigDecimal("80"), "maxScore", new BigDecimal("90")),
                Map.of("level", "B", "minScore", new BigDecimal("70"), "maxScore", new BigDecimal("80")),
                Map.of("level", "C", "minScore", new BigDecimal("60"), "maxScore", new BigDecimal("70")),
                Map.of("level", "D", "minScore", BigDecimal.ZERO, "maxScore", new BigDecimal("60")))));
        entity.setMissingDataPolicy(MissingDataPolicy.ZERO);
        entity.setCreatedBy("system");
        entity.setCreatedAt(Instant.now(clock));
        repository.save(entity);
    }
}
