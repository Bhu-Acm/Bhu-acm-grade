package com.acmgrade.web.reports.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;

public record DashboardReportResponse(
        Long currentPeriodId,
        String currentPeriodName,
        long studentCount,
        long scoredCount,
        BigDecimal averageTotalScore,
        Map<String, Long> levelDistribution,
        Instant latestCalculatedAt) {
}
