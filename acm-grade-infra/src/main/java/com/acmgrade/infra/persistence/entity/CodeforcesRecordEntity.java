package com.acmgrade.infra.persistence.entity;

import com.acmgrade.domain.shared.enums.PlatformDataSourceType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(
        name = "codeforces_records",
        uniqueConstraints = @UniqueConstraint(name = "uk_codeforces_records_period_student", columnNames = {"period_id", "student_id"}))
public class CodeforcesRecordEntity extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "period_id", nullable = false)
    private Long periodId;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "total_solved")
    private Integer totalSolved;

    @Column(name = "difficulty_stats", columnDefinition = "text")
    private String difficultyStats;

    @Column(name = "rating")
    private Integer rating;

    @Column(name = "max_rating")
    private Integer maxRating;

    @Column(name = "contest_count")
    private Integer contestCount;

    @Enumerated(EnumType.STRING)
    @Column(name = "source", nullable = false, length = 32)
    private PlatformDataSourceType source = PlatformDataSourceType.MANUAL;

    @Column(name = "is_manual_override", nullable = false)
    private Boolean manualOverride = Boolean.FALSE;

    @Column(name = "override_reason", length = 512)
    private String overrideReason;

    @Column(name = "updated_by", length = 128)
    private String updatedBy;

    @Column(name = "raw_data", columnDefinition = "text")
    private String rawData;
}
