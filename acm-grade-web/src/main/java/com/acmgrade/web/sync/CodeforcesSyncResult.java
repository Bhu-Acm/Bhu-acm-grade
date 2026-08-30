package com.acmgrade.web.sync;

public record CodeforcesSyncResult(
        String rawResponse,
        Integer totalSolved,
        String difficultyStats,
        Integer rating,
        Integer maxRating,
        Integer contestCount) {
}
