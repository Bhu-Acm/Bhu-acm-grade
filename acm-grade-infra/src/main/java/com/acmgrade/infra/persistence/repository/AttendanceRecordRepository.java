package com.acmgrade.infra.persistence.repository;

import com.acmgrade.infra.persistence.entity.AttendanceRecordEntity;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface AttendanceRecordRepository extends JpaRepository<AttendanceRecordEntity, Long>, JpaSpecificationExecutor<AttendanceRecordEntity> {

    Optional<AttendanceRecordEntity> findByPeriodIdAndStudentId(Long periodId, Long studentId);

    boolean existsByPeriodIdAndStudentId(Long periodId, Long studentId);

    Page<AttendanceRecordEntity> findByPeriodId(Long periodId, Pageable pageable);
}
