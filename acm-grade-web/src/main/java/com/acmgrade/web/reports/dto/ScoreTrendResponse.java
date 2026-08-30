package com.acmgrade.web.reports.dto;

import java.util.List;

public record ScoreTrendResponse(
        Long periodId,
        Long studentId,
        List<com.acmgrade.web.scoring.dto.ScoreTrendPoint> points) {
}
