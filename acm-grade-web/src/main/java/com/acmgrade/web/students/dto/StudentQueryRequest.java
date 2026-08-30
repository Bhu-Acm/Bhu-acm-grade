package com.acmgrade.web.students.dto;

import com.acmgrade.domain.shared.enums.StudentStatus;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record StudentQueryRequest(
        @Min(value = 0, message = "页码不能小于 0")
        int page,

        @Min(value = 1, message = "每页大小不能小于 1")
        @Max(value = 100, message = "每页大小不能大于 100")
        int size,

        String keyword,

        StudentStatus status,

        String className,

        String grade) {
}
