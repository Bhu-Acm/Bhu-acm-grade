package com.acmgrade.web.scoring;

import com.acmgrade.common.api.ApiPageResponse;
import com.acmgrade.infra.persistence.entity.ScoringRuleVersionEntity;
import com.acmgrade.web.scoring.dto.ScoreCalculationResponse;
import com.acmgrade.web.scoring.dto.ScoreSnapshotResponse;
import com.acmgrade.web.scoring.dto.ScoreTrendPoint;
import java.util.List;

public interface ScoreSnapshotService {

    ScoreCalculationResponse calculate(Long periodId, Long ruleVersionId);

    ScoreCalculationResponse preview(Long periodId, ScoringRuleVersionEntity rule);

    ApiPageResponse<ScoreSnapshotResponse> list(Long periodId);

    ScoreSnapshotResponse get(Long periodId, Long studentId);

    List<ScoreTrendPoint> trend(Long periodId, Long studentId);
}
