package com.acmgrade.web.students.dto;

import java.time.Instant;

public record StudentPlatformProfileResponse(
        Long id,
        String studentNo,
        String name,
        String codeforcesHandle,
        String codeforcesUserId,
        String nowcoderHandle,
        String nowcoderUserId,
        Instant updatedAt) {
}
