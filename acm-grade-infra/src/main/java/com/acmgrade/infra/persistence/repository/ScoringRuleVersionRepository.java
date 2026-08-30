package com.acmgrade.infra.persistence.repository;

import com.acmgrade.domain.shared.enums.ScoringRuleStatus;
import com.acmgrade.infra.persistence.entity.ScoringRuleVersionEntity;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ScoringRuleVersionRepository extends JpaRepository<ScoringRuleVersionEntity, Long>, JpaSpecificationExecutor<ScoringRuleVersionEntity> {

    Optional<ScoringRuleVersionEntity> findByVersion(String version);

    List<ScoringRuleVersionEntity> findByStatusOrderByCreatedAtDesc(ScoringRuleStatus status);

    Optional<ScoringRuleVersionEntity> findFirstByStatusOrderByPublishedAtDescIdDesc(ScoringRuleStatus status);
}
