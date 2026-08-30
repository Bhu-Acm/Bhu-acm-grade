package com.acmgrade.infra.persistence.entity;

import com.acmgrade.domain.shared.enums.MissingDataPolicy;
import com.acmgrade.domain.shared.enums.ScoringRuleStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "scoring_rule_versions")
public class ScoringRuleVersionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "version", nullable = false, unique = true, length = 64)
    private String version;

    @Column(name = "name", nullable = false, length = 128)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 32)
    private ScoringRuleStatus status = ScoringRuleStatus.DRAFT;

    @Column(name = "weights", nullable = false, columnDefinition = "text")
    private String weights;

    @Column(name = "attendance_config", nullable = false, columnDefinition = "text")
    private String attendanceConfig;

    @Column(name = "nowcoder_config", nullable = false, columnDefinition = "text")
    private String nowcoderConfig;

    @Column(name = "codeforces_config", nullable = false, columnDefinition = "text")
    private String codeforcesConfig;

    @Column(name = "levels", nullable = false, columnDefinition = "text")
    private String levels;

    @Enumerated(EnumType.STRING)
    @Column(name = "missing_data_policy", nullable = false, length = 32)
    private MissingDataPolicy missingDataPolicy = MissingDataPolicy.ZERO;

    @Column(name = "published_at")
    private java.time.Instant publishedAt;

    @Column(name = "created_by", length = 128)
    private String createdBy;

    @Column(name = "created_at", nullable = false)
    private java.time.Instant createdAt;
}
