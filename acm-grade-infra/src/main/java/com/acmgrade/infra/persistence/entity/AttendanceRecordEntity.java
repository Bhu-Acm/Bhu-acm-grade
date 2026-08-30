package com.acmgrade.infra.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.math.BigDecimal;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(
        name = "attendance_records",
        uniqueConstraints = @UniqueConstraint(name = "uk_attendance_period_student", columnNames = {"period_id", "student_id"}))
public class AttendanceRecordEntity extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "period_id", nullable = false)
    private Long periodId;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "required_count", nullable = false, precision = 10, scale = 2)
    private BigDecimal requiredCount;

    @Column(name = "present_count", nullable = false, precision = 10, scale = 2)
    private BigDecimal presentCount;

    @Column(name = "late_count", nullable = false, precision = 10, scale = 2)
    private BigDecimal lateCount;

    @Column(name = "leave_count", nullable = false, precision = 10, scale = 2)
    private BigDecimal leaveCount;

    @Column(name = "absent_count", nullable = false, precision = 10, scale = 2)
    private BigDecimal absentCount;

    @Column(name = "remark", length = 512)
    private String remark;
}
