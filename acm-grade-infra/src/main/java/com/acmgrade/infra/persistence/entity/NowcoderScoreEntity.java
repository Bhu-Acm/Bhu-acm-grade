package com.acmgrade.infra.persistence.entity;

import com.acmgrade.domain.shared.enums.PlatformDataSourceType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Enumerated;
import jakarta.persistence.EnumType;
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
        name = "nowcoder_scores",
        uniqueConstraints = @UniqueConstraint(name = "uk_nowcoder_scores_contest_student", columnNames = {"contest_id", "student_id"}))
public class NowcoderScoreEntity extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "contest_id", nullable = false)
    private Long contestId;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "rank")
    private Integer rank;

    @Column(name = "solved_count")
    private Integer solvedCount;

    @Enumerated(EnumType.STRING)
    @Column(name = "source", nullable = false, length = 32)
    private PlatformDataSourceType source = PlatformDataSourceType.MANUAL;

    @Column(name = "is_manual_override", nullable = false)
    private Boolean manualOverride = Boolean.FALSE;

    @Column(name = "raw_data", columnDefinition = "text")
    private String rawData;

    @Column(name = "override_reason", length = 512)
    private String overrideReason;

    @Column(name = "updated_by", length = 128)
    private String updatedBy;

    @Column(name = "remark", length = 512)
    private String remark;
}
