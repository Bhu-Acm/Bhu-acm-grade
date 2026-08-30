package com.acmgrade.infra.persistence.repository;

import com.acmgrade.infra.persistence.entity.ScoreSnapshotEntity;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ScoreSnapshotRepository extends JpaRepository<ScoreSnapshotEntity, Long>, JpaSpecificationExecutor<ScoreSnapshotEntity> {

    Optional<ScoreSnapshotEntity> findByPeriodIdAndStudentIdAndRuleVersionId(Long periodId, Long studentId, Long ruleVersionId);

    Optional<ScoreSnapshotEntity> findFirstByPeriodIdAndStudentIdOrderByCalculatedAtDescIdDesc(Long periodId, Long studentId);

    List<ScoreSnapshotEntity> findByPeriodIdAndRuleVersionIdOrderByRankAscStudentIdAsc(Long periodId, Long ruleVersionId);

    List<ScoreSnapshotEntity> findByPeriodIdOrderByRankAscStudentIdAsc(Long periodId);

    List<ScoreSnapshotEntity> findByPeriodIdAndStudentIdOrderByCalculatedAtDescIdDesc(Long periodId, Long studentId);
}
