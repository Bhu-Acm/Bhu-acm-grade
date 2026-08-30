package com.acmgrade.web.attendance;

import com.acmgrade.common.api.ApiPageResponse;
import com.acmgrade.common.exception.BusinessException;
import com.acmgrade.common.exception.ErrorCode;
import com.acmgrade.domain.shared.enums.ExamPeriodStatus;
import com.acmgrade.infra.persistence.entity.AttendanceRecordEntity;
import com.acmgrade.infra.persistence.entity.ExamPeriodEntity;
import com.acmgrade.infra.persistence.entity.StudentEntity;
import com.acmgrade.infra.persistence.repository.AttendanceRecordRepository;
import com.acmgrade.infra.persistence.repository.ExamPeriodRepository;
import com.acmgrade.infra.persistence.repository.StudentRepository;
import com.acmgrade.web.audit.AuditLogService;
import com.acmgrade.web.attendance.dto.AttendanceCreateRequest;
import com.acmgrade.web.attendance.dto.AttendanceQueryRequest;
import com.acmgrade.web.attendance.dto.AttendanceResponse;
import com.acmgrade.web.attendance.dto.AttendanceUpdateRequest;
import java.math.BigDecimal;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AttendanceServiceImpl implements AttendanceService {

    private final AttendanceRecordRepository attendanceRecordRepository;
    private final ExamPeriodRepository examPeriodRepository;
    private final StudentRepository studentRepository;
    private final AuditLogService auditLogService;

    public AttendanceServiceImpl(AttendanceRecordRepository attendanceRecordRepository,
                                 ExamPeriodRepository examPeriodRepository,
                                 StudentRepository studentRepository,
                                 AuditLogService auditLogService) {
        this.attendanceRecordRepository = attendanceRecordRepository;
        this.examPeriodRepository = examPeriodRepository;
        this.studentRepository = studentRepository;
        this.auditLogService = auditLogService;
    }

    @Override
    @Transactional(readOnly = true)
    public ApiPageResponse<AttendanceResponse> list(Long periodId, AttendanceQueryRequest request) {
        ensurePeriodExists(periodId);
        Pageable pageable = PageRequest.of(request.page(), request.size(), Sort.by(Sort.Direction.ASC, "studentId"));
        Specification<AttendanceRecordEntity> spec = (root, query, cb) -> cb.equal(root.get("periodId"), periodId);
        var page = attendanceRecordRepository.findAll(spec, pageable);
        return new ApiPageResponse<>(
                page.getContent().stream().map(this::toResponse).toList(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages());
    }

    @Override
    @Transactional
    public AttendanceResponse create(Long periodId, AttendanceCreateRequest request) {
        ExamPeriodEntity period = ensureEditablePeriod(periodId);
        StudentEntity student = ensureStudentExists(request.studentId());
        if (attendanceRecordRepository.existsByPeriodIdAndStudentId(periodId, student.getId())) {
            throw new BusinessException(ErrorCode.ATTENDANCE_ALREADY_EXISTS);
        }
        validateCounts(request.requiredCount(), request.presentCount(), request.lateCount(), request.leaveCount(), request.absentCount());
        AttendanceRecordEntity entity = new AttendanceRecordEntity();
        entity.setPeriodId(period.getId());
        entity.setStudentId(student.getId());
        applyCounts(entity, request);
        AttendanceRecordEntity saved = attendanceRecordRepository.save(entity);
        auditLogService.record("ATTENDANCE_CREATE", "attendance", String.valueOf(saved.getId()), null, toResponse(saved));
        return toResponse(saved);
    }

    @Override
    @Transactional
    public AttendanceResponse update(Long id, AttendanceUpdateRequest request) {
        AttendanceRecordEntity entity = findAttendance(id);
        ensureEditablePeriod(entity.getPeriodId());
        StudentEntity student = ensureStudentExists(request.studentId());
        AttendanceResponse before = toResponse(entity);
        if (!entity.getStudentId().equals(student.getId())
                && attendanceRecordRepository.existsByPeriodIdAndStudentId(entity.getPeriodId(), student.getId())) {
            throw new BusinessException(ErrorCode.ATTENDANCE_ALREADY_EXISTS);
        }
        validateCounts(request.requiredCount(), request.presentCount(), request.lateCount(), request.leaveCount(), request.absentCount());
        entity.setStudentId(student.getId());
        applyCounts(entity, request);
        AttendanceRecordEntity saved = attendanceRecordRepository.save(entity);
        auditLogService.record("ATTENDANCE_UPDATE", "attendance", String.valueOf(saved.getId()), before, toResponse(saved));
        return toResponse(saved);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        AttendanceRecordEntity entity = findAttendance(id);
        ensureEditablePeriod(entity.getPeriodId());
        AttendanceResponse before = toResponse(entity);
        attendanceRecordRepository.delete(entity);
        auditLogService.record("ATTENDANCE_DELETE", "attendance", String.valueOf(id), before, null);
    }

    private AttendanceRecordEntity findAttendance(Long id) {
        return attendanceRecordRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.ATTENDANCE_NOT_FOUND));
    }

    private ExamPeriodEntity ensureEditablePeriod(Long periodId) {
        ExamPeriodEntity period = ensurePeriodExists(periodId);
        if (period.getStatus() == ExamPeriodStatus.CLOSED) {
            throw new BusinessException(ErrorCode.PERIOD_LOCKED);
        }
        return period;
    }

    private ExamPeriodEntity ensurePeriodExists(Long periodId) {
        return examPeriodRepository.findById(periodId)
                .orElseThrow(() -> new BusinessException(ErrorCode.PERIOD_NOT_FOUND));
    }

    private StudentEntity ensureStudentExists(Long studentId) {
        return studentRepository.findById(studentId)
                .orElseThrow(() -> new BusinessException(ErrorCode.STUDENT_NOT_FOUND));
    }

    private void validateCounts(BigDecimal requiredCount,
                                BigDecimal presentCount,
                                BigDecimal lateCount,
                                BigDecimal leaveCount,
                                BigDecimal absentCount) {
        if (requiredCount.signum() < 0
                || presentCount.signum() < 0
                || lateCount.signum() < 0
                || leaveCount.signum() < 0
                || absentCount.signum() < 0) {
            throw new BusinessException(ErrorCode.ATTENDANCE_INVALID_DATA);
        }
    }

    private void applyCounts(AttendanceRecordEntity entity, AttendanceCreateRequest request) {
        entity.setRequiredCount(request.requiredCount());
        entity.setPresentCount(request.presentCount());
        entity.setLateCount(request.lateCount());
        entity.setLeaveCount(request.leaveCount());
        entity.setAbsentCount(request.absentCount());
        entity.setRemark(request.remark());
    }

    private void applyCounts(AttendanceRecordEntity entity, AttendanceUpdateRequest request) {
        entity.setRequiredCount(request.requiredCount());
        entity.setPresentCount(request.presentCount());
        entity.setLateCount(request.lateCount());
        entity.setLeaveCount(request.leaveCount());
        entity.setAbsentCount(request.absentCount());
        entity.setRemark(request.remark());
    }

    private AttendanceResponse toResponse(AttendanceRecordEntity entity) {
        return new AttendanceResponse(
                entity.getId(),
                entity.getPeriodId(),
                entity.getStudentId(),
                entity.getRequiredCount(),
                entity.getPresentCount(),
                entity.getLateCount(),
                entity.getLeaveCount(),
                entity.getAbsentCount(),
                entity.getRemark(),
                entity.getCreatedAt(),
                entity.getUpdatedAt());
    }
}
