package com.acmgrade.infra.persistence.repository;

import com.acmgrade.infra.persistence.entity.CodeforcesRecordEntity;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface CodeforcesRecordRepository extends JpaRepository<CodeforcesRecordEntity, Long>, JpaSpecificationExecutor<CodeforcesRecordEntity> {

    Optional<CodeforcesRecordEntity> findByPeriodIdAndStudentId(Long periodId, Long studentId);

    boolean existsByPeriodIdAndStudentId(Long periodId, Long studentId);

    List<CodeforcesRecordEntity> findByPeriodIdOrderByStudentIdAsc(Long periodId);

    List<CodeforcesRecordEntity> findByStudentIdOrderByUpdatedAtDescIdDesc(Long studentId);
}
