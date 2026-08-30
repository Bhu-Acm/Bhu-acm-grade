package com.acmgrade.web.reports;

import com.acmgrade.web.reports.dto.DashboardReportResponse;
import com.acmgrade.web.reports.dto.DistributionPoint;
import com.acmgrade.web.reports.dto.ScoreTrendResponse;
import java.util.List;

public interface ReportService {

    DashboardReportResponse dashboard();

    List<DistributionPoint> levelDistribution(Long periodId);

    List<DistributionPoint> rankDistribution(Long periodId);

    ScoreTrendResponse scoreTrend(Long periodId, Long studentId);
}
