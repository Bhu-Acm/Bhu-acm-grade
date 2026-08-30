package com.acmgrade.web.attendance.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record AttendanceCreateRequest(
        @NotNull(message = "学生ID不能为空")
        Long studentId,

        @NotNull(message = "应到次数不能为空")
        @DecimalMin(value = "0", inclusive = true, message = "应到次数不能小于 0")
        BigDecimal requiredCount,

        @NotNull(message = "出勤次数不能为空")
        @DecimalMin(value = "0", inclusive = true, message = "出勤次数不能小于 0")
        BigDecimal presentCount,

        @NotNull(message = "迟到次数不能为空")
        @DecimalMin(value = "0", inclusive = true, message = "迟到次数不能小于 0")
        BigDecimal lateCount,

        @NotNull(message = "请假次数不能为空")
        @DecimalMin(value = "0", inclusive = true, message = "请假次数不能小于 0")
        BigDecimal leaveCount,

        @NotNull(message = "缺勤次数不能为空")
        @DecimalMin(value = "0", inclusive = true, message = "缺勤次数不能小于 0")
        BigDecimal absentCount,

        @Size(max = 512, message = "备注长度不能超过 512")
        String remark) {
}
