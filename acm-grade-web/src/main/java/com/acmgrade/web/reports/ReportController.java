package com.acmgrade.web.reports;

import com.acmgrade.common.api.ApiResponse;
import com.acmgrade.web.reports.dto.DashboardReportResponse;
import com.acmgrade.web.reports.dto.DistributionPoint;
import com.acmgrade.web.reports.dto.ScoreTrendResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/dashboard")
    @PreAuthorize("hasAuthority('report:read')")
    public ApiResponse<DashboardReportResponse> dashboard() {
        return ApiResponse.success(reportService.dashboard());
    }

    @GetMapping("/periods/{periodId}/levels")
    @PreAuthorize("hasAuthority('report:read')")
    public ApiResponse<java.util.List<DistributionPoint>> levels(@PathVariable("periodId") Long periodId) {
        return ApiResponse.success(reportService.levelDistribution(periodId));
    }

    @GetMapping("/periods/{periodId}/ranks")
    @PreAuthorize("hasAuthority('report:read')")
    public ApiResponse<java.util.List<DistributionPoint>> ranks(@PathVariable("periodId") Long periodId) {
        return ApiResponse.success(reportService.rankDistribution(periodId));
    }

    @GetMapping("/periods/{periodId}/students/{studentId}/trend")
    @PreAuthorize("hasAuthority('report:read')")
    public ApiResponse<ScoreTrendResponse> trend(@PathVariable("periodId") Long periodId,
                                                 @PathVariable("studentId") Long studentId) {
        return ApiResponse.success(reportService.scoreTrend(periodId, studentId));
    }
}
