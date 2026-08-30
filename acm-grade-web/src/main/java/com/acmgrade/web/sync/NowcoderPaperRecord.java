package com.acmgrade.web.sync;

import java.math.BigDecimal;
import java.time.Instant;

public record NowcoderPaperRecord(
        Long paperId,
        String paperName,
        Integer numberRank,
        Integer rightCount,
        Integer questionCount,
        Integer paperOpenCount,
        BigDecimal score,
        BigDecimal paperScore,
        Instant createdAt,
        Instant finishedAt,
        String reportLink,
        String rawJson) {
}
