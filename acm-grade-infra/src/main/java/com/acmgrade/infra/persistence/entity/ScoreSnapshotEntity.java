package com.acmgrade.infra.persistence.entity;

import com.acmgrade.domain.shared.enums.ScoreSnapshotStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.math.BigDecimal;
import java.time.Instant;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(
        name = "score_snapshots",
        uniqueConstraints = @UniqueConstraint(name = "uk_score_snapshots_period_student_rule", columnNames = {"period_id", "student_id", "rule_version_id"}))
public class ScoreSnapshotEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "period_id", nullable = false)
    private Long periodId;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "rule_version_id", nullable = false)
    private Long ruleVersionId;

    @Column(name = "attendance_score", precision = 10, scale = 2)
    private BigDecimal attendanceScore;

    @Column(name = "nowcoder_score", precision = 10, scale = 2)
    private BigDecimal nowcoderScore;

    @Column(name = "codeforces_score", precision = 10, scale = 2)
    private BigDecimal codeforcesScore;

    @Column(name = "total_score", precision = 10, scale = 2)
    private BigDecimal totalScore;

    @Column(name = "level", length = 16)
    private String level;

    @Column(name = "rank")
    private Integer rank;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 32)
    private ScoreSnapshotStatus status = ScoreSnapshotStatus.COMPLETE;

    @Column(name = "details", columnDefinition = "text")
    private String details;

    @Column(name = "calculated_at", nullable = false)
    private Instant calculatedAt;
}
