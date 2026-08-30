package com.acmgrade.infra.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "nowcoder_contests")
public class NowcoderContestEntity extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "period_id", nullable = false)
    private Long periodId;

    @Column(name = "paper_id")
    private Long paperId;

    @Column(name = "name", nullable = false, length = 128)
    private String name;

    @Column(name = "contest_date", nullable = false)
    private LocalDate contestDate;

    @Column(name = "participant_count", nullable = false)
    private Integer participantCount;

    @Column(name = "source_url", length = 512)
    private String sourceUrl;
}
