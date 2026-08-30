package com.acmgrade.web.attendance.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record AttendanceResponse(
        Long id,
        Long periodId,
        Long studentId,
        BigDecimal requiredCount,
        BigDecimal presentCount,
        BigDecimal lateCount,
        BigDecimal leaveCount,
        BigDecimal absentCount,
        String remark,
        Instant createdAt,
        Instant updatedAt) {
}
