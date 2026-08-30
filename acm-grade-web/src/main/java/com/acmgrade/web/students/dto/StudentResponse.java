package com.acmgrade.web.students.dto;

import com.acmgrade.domain.shared.enums.StudentStatus;
import java.time.Instant;

public record StudentResponse(
        Long id,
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
        StudentStatus status,
        Instant createdAt,
        Instant updatedAt) {
}
