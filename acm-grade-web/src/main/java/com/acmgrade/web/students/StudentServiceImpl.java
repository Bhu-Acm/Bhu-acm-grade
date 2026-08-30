package com.acmgrade.web.students;

import com.acmgrade.common.api.ApiPageResponse;
import com.acmgrade.common.exception.BusinessException;
import com.acmgrade.common.exception.ErrorCode;
import com.acmgrade.domain.shared.enums.StudentStatus;
import com.acmgrade.infra.persistence.entity.StudentEntity;
import com.acmgrade.infra.persistence.repository.StudentRepository;
import com.acmgrade.web.audit.AuditLogService;
import com.acmgrade.web.students.dto.StudentCreateRequest;
import com.acmgrade.web.students.dto.StudentPlatformProfileResponse;
import com.acmgrade.web.students.dto.StudentPlatformProfileUpdateRequest;
import com.acmgrade.web.students.dto.StudentQueryRequest;
import com.acmgrade.web.students.dto.StudentResponse;
import com.acmgrade.web.students.dto.StudentUpdateRequest;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StudentServiceImpl implements StudentService {

    private final StudentRepository studentRepository;
    private final AuditLogService auditLogService;

    public StudentServiceImpl(StudentRepository studentRepository, AuditLogService auditLogService) {
        this.studentRepository = studentRepository;
        this.auditLogService = auditLogService;
    }

    @Override
    @Transactional(readOnly = true)
    public ApiPageResponse<StudentResponse> list(StudentQueryRequest request) {
        Pageable pageable = PageRequest.of(request.page(), request.size(), Sort.by(Sort.Direction.ASC, "studentNo"));
        Specification<StudentEntity> spec = Specification.where(keywordSpec(request.keyword()))
                .and(statusSpec(request.status()))
                .and(eqSpec("className", request.className()))
                .and(eqSpec("grade", request.grade()));
        var page = studentRepository.findAll(spec, pageable);
        return new ApiPageResponse<>(
                page.getContent().stream().map(this::toResponse).toList(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages());
    }

    @Override
    @Transactional(readOnly = true)
    public StudentResponse get(Long id) {
        return toResponse(findStudent(id));
    }

    @Override
    @Transactional
    public StudentResponse create(StudentCreateRequest request) {
        String studentNo = normalizeRequired(request.studentNo(), "studentNo");
        if (studentRepository.existsByStudentNo(studentNo)) {
            throw new BusinessException(ErrorCode.STUDENT_ALREADY_EXISTS);
        }
        StudentEntity student = new StudentEntity();
        apply(student, request);
        StudentEntity saved = studentRepository.save(student);
        auditLogService.record("STUDENT_CREATE", "students", String.valueOf(saved.getId()), null, toResponse(saved));
        return toResponse(saved);
    }

    @Override
    @Transactional
    public StudentResponse update(Long id, StudentUpdateRequest request) {
        StudentEntity student = findStudent(id);
        StudentResponse before = toResponse(student);
        String studentNo = normalizeRequired(request.studentNo(), "studentNo");
        if (!Objects.equals(student.getStudentNo(), studentNo) && studentRepository.existsByStudentNo(studentNo)) {
            throw new BusinessException(ErrorCode.STUDENT_ALREADY_EXISTS);
        }
        apply(student, request);
        StudentEntity saved = studentRepository.save(student);
        auditLogService.record("STUDENT_UPDATE", "students", String.valueOf(saved.getId()), before, toResponse(saved));
        return toResponse(saved);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        StudentEntity student = findStudent(id);
        StudentResponse before = toResponse(student);
        student.setStatus(StudentStatus.DISABLED);
        StudentEntity saved = studentRepository.save(student);
        auditLogService.record("STUDENT_DISABLE", "students", String.valueOf(saved.getId()), before, toResponse(saved));
    }

    @Override
    @Transactional(readOnly = true)
    public StudentPlatformProfileResponse getPlatformProfiles(Long id) {
        return toPlatformProfileResponse(findStudent(id));
    }

    @Override
    @Transactional
    public StudentPlatformProfileResponse updatePlatformProfiles(Long id, StudentPlatformProfileUpdateRequest request) {
        StudentEntity student = findStudent(id);
        StudentPlatformProfileResponse before = toPlatformProfileResponse(student);
        student.setCodeforcesHandle(blankToNull(request.codeforcesHandle()));
        student.setCodeforcesUserId(blankToNull(request.codeforcesUserId()));
        student.setNowcoderHandle(blankToNull(request.nowcoderHandle()));
        student.setNowcoderUserId(blankToNull(request.nowcoderUserId()));
        StudentEntity saved = studentRepository.save(student);
        auditLogService.record("STUDENT_PLATFORM_PROFILE_UPDATE", "students", String.valueOf(saved.getId()), before, toPlatformProfileResponse(saved));
        return toPlatformProfileResponse(saved);
    }

    private StudentEntity findStudent(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.STUDENT_NOT_FOUND));
    }

    private void apply(StudentEntity student, StudentCreateRequest request) {
        applyFields(student, request.studentNo(), request.name(), request.className(), request.grade(), request.phone(),
                request.email(), request.codeforcesHandle(), request.codeforcesUserId(), request.nowcoderHandle(),
                request.nowcoderUserId(), request.status());
    }

    private void apply(StudentEntity student, StudentUpdateRequest request) {
        applyFields(student, request.studentNo(), request.name(), request.className(), request.grade(), request.phone(),
                request.email(), request.codeforcesHandle(), request.codeforcesUserId(), request.nowcoderHandle(),
                request.nowcoderUserId(), request.status());
    }

    private void applyFields(StudentEntity student,
                             String studentNo,
                             String name,
                             String className,
                             String grade,
                             String phone,
                             String email,
                             String codeforcesHandle,
                             String codeforcesUserId,
                             String nowcoderHandle,
                             String nowcoderUserId,
                             StudentStatus status) {
        student.setStudentNo(normalizeRequired(studentNo, "studentNo"));
        student.setName(normalizeRequired(name, "name"));
        student.setClassName(blankToNull(className));
        student.setGrade(blankToNull(grade));
        student.setPhone(blankToNull(phone));
        student.setEmail(blankToNull(email));
        student.setCodeforcesHandle(blankToNull(codeforcesHandle));
        student.setCodeforcesUserId(blankToNull(codeforcesUserId));
        student.setNowcoderHandle(blankToNull(nowcoderHandle));
        student.setNowcoderUserId(blankToNull(nowcoderUserId));
        student.setStatus(status);
    }

    private StudentResponse toResponse(StudentEntity student) {
        return new StudentResponse(
                student.getId(),
                student.getStudentNo(),
                student.getName(),
                student.getClassName(),
                student.getGrade(),
                student.getPhone(),
                student.getEmail(),
                student.getCodeforcesHandle(),
                student.getCodeforcesUserId(),
                student.getNowcoderHandle(),
                student.getNowcoderUserId(),
                student.getStatus(),
                student.getCreatedAt(),
                student.getUpdatedAt());
    }

    private StudentPlatformProfileResponse toPlatformProfileResponse(StudentEntity student) {
        return new StudentPlatformProfileResponse(
                student.getId(),
                student.getStudentNo(),
                student.getName(),
                student.getCodeforcesHandle(),
                student.getCodeforcesUserId(),
                student.getNowcoderHandle(),
                student.getNowcoderUserId(),
                student.getUpdatedAt());
    }

    private Specification<StudentEntity> keywordSpec(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return (root, query, cb) -> cb.conjunction();
        }
        String pattern = "%" + keyword.trim().toLowerCase() + "%";
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.like(cb.lower(root.get("studentNo")), pattern));
            predicates.add(cb.like(cb.lower(root.get("name")), pattern));
            predicates.add(cb.like(cb.lower(root.get("className")), pattern));
            predicates.add(cb.like(cb.lower(root.get("grade")), pattern));
            return cb.or(predicates.toArray(Predicate[]::new));
        };
    }

    private Specification<StudentEntity> statusSpec(StudentStatus status) {
        if (status == null) {
            return (root, query, cb) -> cb.conjunction();
        }
        return (root, query, cb) -> cb.equal(root.get("status"), status);
    }

    private Specification<StudentEntity> eqSpec(String field, String value) {
        if (value == null || value.isBlank()) {
            return (root, query, cb) -> cb.conjunction();
        }
        String normalized = value.trim().toLowerCase();
        return (root, query, cb) -> cb.equal(cb.lower(root.get(field)), normalized);
    }

    private String normalizeRequired(String value, String fieldName) {
        String normalized = blankToNull(value);
        if (normalized == null) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, fieldName + "不能为空");
        }
        return normalized;
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
