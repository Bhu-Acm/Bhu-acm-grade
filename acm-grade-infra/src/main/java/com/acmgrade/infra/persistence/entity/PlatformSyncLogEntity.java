package com.acmgrade.infra.persistence.entity;

import com.acmgrade.domain.shared.enums.PlatformSyncStatus;
import com.acmgrade.domain.shared.enums.PlatformType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "platform_sync_logs")
public class PlatformSyncLogEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "student_id")
    private Long studentId;

    @Column(name = "period_id")
    private Long periodId;

    @Enumerated(EnumType.STRING)
    @Column(name = "platform", nullable = false, length = 32)
    private PlatformType platform;

    @Column(name = "identifier", length = 128)
    private String identifier;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 32)
    private PlatformSyncStatus status = PlatformSyncStatus.PENDING;

    @Column(name = "requested_by", length = 128)
    private String requestedBy;

    @Column(name = "error_message", length = 512)
    private String errorMessage;

    @Column(name = "raw_response", columnDefinition = "text")
    private String rawResponse;

    @Column(name = "started_at")
    private Instant startedAt;

    @Column(name = "finished_at")
    private Instant finishedAt;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
}
