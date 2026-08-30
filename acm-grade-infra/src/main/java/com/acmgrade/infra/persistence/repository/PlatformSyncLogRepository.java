package com.acmgrade.infra.persistence.repository;

import com.acmgrade.domain.shared.enums.PlatformSyncStatus;
import com.acmgrade.domain.shared.enums.PlatformType;
import com.acmgrade.infra.persistence.entity.PlatformSyncLogEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface PlatformSyncLogRepository extends JpaRepository<PlatformSyncLogEntity, Long>, JpaSpecificationExecutor<PlatformSyncLogEntity> {

    List<PlatformSyncLogEntity> findByPlatformOrderByCreatedAtDesc(PlatformType platform);

    List<PlatformSyncLogEntity> findByStatusOrderByCreatedAtDesc(PlatformSyncStatus status);
}
