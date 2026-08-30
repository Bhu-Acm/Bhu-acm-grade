package com.acmgrade.web.scoring;

import com.acmgrade.common.api.ApiPageResponse;
import com.acmgrade.web.scoring.dto.ScoreCalculationResponse;
import com.acmgrade.web.scoring.dto.ScoringRulePreviewRequest;
import com.acmgrade.web.scoring.dto.ScoringRuleVersionCreateRequest;
import com.acmgrade.web.scoring.dto.ScoringRuleVersionResponse;
import com.acmgrade.web.scoring.dto.ScoringRuleVersionUpdateRequest;

public interface ScoringRuleVersionService {

    ApiPageResponse<ScoringRuleVersionResponse> list();

    ScoringRuleVersionResponse get(Long id);

    ScoringRuleVersionResponse createDraft(ScoringRuleVersionCreateRequest request);

    ScoringRuleVersionResponse update(Long id, ScoringRuleVersionUpdateRequest request);

    ScoringRuleVersionResponse publish(Long id);

    ScoringRuleVersionResponse archive(Long id);

    ScoreCalculationResponse preview(Long id, ScoringRulePreviewRequest request);

    ApiPageResponse<ScoringRuleVersionResponse> history(Long id);
}
