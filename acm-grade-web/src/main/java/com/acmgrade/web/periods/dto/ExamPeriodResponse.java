package com.acmgrade.web.periods.dto;

import com.acmgrade.domain.shared.enums.ExamPeriodStatus;
import java.time.Instant;
import java.time.LocalDate;

public record ExamPeriodResponse(
        Long id,
        String name,
        LocalDate startDate,
        LocalDate endDate,
        ExamPeriodStatus status,
        Long ruleVersionId,
        Instant createdAt,
        Instant updatedAt) {
}
