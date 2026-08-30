package com.acmgrade.web.reports;

import com.acmgrade.infra.persistence.entity.ExamPeriodEntity;
import com.acmgrade.infra.persistence.entity.ScoreSnapshotEntity;
import com.acmgrade.infra.persistence.repository.ExamPeriodRepository;
import com.acmgrade.infra.persistence.repository.ScoreSnapshotRepository;
import com.acmgrade.infra.persistence.repository.StudentRepository;
import com.acmgrade.web.reports.dto.DashboardReportResponse;
import com.acmgrade.web.reports.dto.DistributionPoint;
import com.acmgrade.web.reports.dto.ScoreTrendResponse;
import com.acmgrade.web.scoring.ScoreSnapshotService;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReportServiceImpl implements ReportService {

    private final ExamPeriodRepository examPeriodRepository;
    private final StudentRepository studentRepository;
    private final ScoreSnapshotRepository snapshotRepository;
    private final ScoreSnapshotService scoreSnapshotService;

    public ReportServiceImpl(ExamPeriodRepository examPeriodRepository,
                             StudentRepository studentRepository,
                             ScoreSnapshotRepository snapshotRepository,
                             ScoreSnapshotService scoreSnapshotService) {
        this.examPeriodRepository = examPeriodRepository;
        this.studentRepository = studentRepository;
        this.snapshotRepository = snapshotRepository;
        this.scoreSnapshotService = scoreSnapshotService;
    }

    @Override
    @Transactional(readOnly = true)
    public DashboardReportResponse dashboard() {
        ExamPeriodEntity latestPeriod = examPeriodRepository.findAll(Sort.by(Sort.Direction.DESC, "startDate")).stream()
                .findFirst()
                .orElse(null);
        Long currentPeriodId = latestPeriod == null ? null : latestPeriod.getId();
        String currentPeriodName = latestPeriod == null ? null : latestPeriod.getName();
        long studentCount = studentRepository.count();
        List<ScoreSnapshotEntity> snapshots = currentPeriodId == null ? List.of() : snapshotRepository.findByPeriodIdOrderByRankAscStudentIdAsc(currentPeriodId);
        long scoredCount = snapshots.size();
        BigDecimal averageTotalScore = snapshots.stream()
                .map(ScoreSnapshotEntity::getTotalScore)
                .filter(java.util.Objects::nonNull)
                .reduce((a, b) -> a.add(b))
                .map(sum -> sum.divide(BigDecimal.valueOf(Math.max(1, snapshots.stream().filter(s -> s.getTotalScore() != null).count())), 2, java.math.RoundingMode.HALF_UP))
                .orElse(BigDecimal.ZERO);
        Map<String, Long> distribution = new LinkedHashMap<>();
        for (ScoreSnapshotEntity snapshot : snapshots) {
            if (snapshot.getLevel() != null) {
                distribution.merge(snapshot.getLevel(), 1L, Long::sum);
            }
        }
        Instant latestCalculatedAt = snapshots.stream()
                .map(ScoreSnapshotEntity::getCalculatedAt)
                .filter(java.util.Objects::nonNull)
                .max(Comparator.naturalOrder())
                .orElse(null);
        return new DashboardReportResponse(currentPeriodId, currentPeriodName, studentCount, scoredCount, averageTotalScore, distribution, latestCalculatedAt);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DistributionPoint> levelDistribution(Long periodId) {
        return snapshotRepository.findByPeriodIdOrderByRankAscStudentIdAsc(periodId).stream()
                .collect(java.util.stream.Collectors.groupingBy(ScoreSnapshotEntity::getLevel, LinkedHashMap::new, java.util.stream.Collectors.counting()))
                .entrySet().stream()
                .map(entry -> new DistributionPoint(entry.getKey(), entry.getValue()))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<DistributionPoint> rankDistribution(Long periodId) {
        List<ScoreSnapshotEntity> snapshots = snapshotRepository.findByPeriodIdOrderByRankAscStudentIdAsc(periodId);
        Map<String, Long> buckets = new LinkedHashMap<>();
        for (ScoreSnapshotEntity snapshot : snapshots) {
            int rank = snapshot.getRank() == null ? 0 : snapshot.getRank();
            String label = rank <= 10 ? "1-10" : rank <= 20 ? "11-20" : rank <= 50 ? "21-50" : "50+";
            buckets.merge(label, 1L, Long::sum);
        }
        return buckets.entrySet().stream().map(entry -> new DistributionPoint(entry.getKey(), entry.getValue())).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ScoreTrendResponse scoreTrend(Long periodId, Long studentId) {
        return new ScoreTrendResponse(periodId, studentId, scoreSnapshotService.trend(periodId, studentId));
    }
}
