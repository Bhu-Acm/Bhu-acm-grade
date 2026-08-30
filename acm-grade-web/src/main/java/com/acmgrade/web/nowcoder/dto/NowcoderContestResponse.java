package com.acmgrade.web.nowcoder.dto;

import java.time.Instant;
import java.time.LocalDate;

public record NowcoderContestResponse(
        Long id,
        Long periodId,
        Long paperId,
        String name,
        LocalDate contestDate,
        Integer participantCount,
        String sourceUrl,
        Instant createdAt,
        Instant updatedAt) {
}
