package com.acmgrade.infra.persistence.repository;

import com.acmgrade.infra.persistence.entity.StudentEntity;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface StudentRepository extends JpaRepository<StudentEntity, Long>, JpaSpecificationExecutor<StudentEntity> {

    Optional<StudentEntity> findByStudentNo(String studentNo);

    boolean existsByStudentNo(String studentNo);

    Page<StudentEntity> findByNameContainingIgnoreCaseOrStudentNoContainingIgnoreCase(String name, String studentNo, Pageable pageable);
}
