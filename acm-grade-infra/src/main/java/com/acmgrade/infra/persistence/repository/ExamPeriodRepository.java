package com.acmgrade.infra.persistence.repository;

import com.acmgrade.infra.persistence.entity.ExamPeriodEntity;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ExamPeriodRepository extends JpaRepository<ExamPeriodEntity, Long>, JpaSpecificationExecutor<ExamPeriodEntity> {

    Optional<ExamPeriodEntity> findByName(String name);

    boolean existsByName(String name);
}
