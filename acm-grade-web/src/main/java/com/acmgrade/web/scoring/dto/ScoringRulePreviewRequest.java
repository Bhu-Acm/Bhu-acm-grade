package com.acmgrade.web.scoring.dto;

import jakarta.validation.constraints.NotNull;

public record ScoringRulePreviewRequest(
        @NotNull(message = "考核周期ID不能为空")
        Long periodId) {
}
