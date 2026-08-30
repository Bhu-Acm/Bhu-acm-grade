package com.acmgrade.web.scoring.model;

import com.acmgrade.domain.shared.enums.AggregationStrategy;

public record NowcoderScoreConfig(
        AggregationStrategy aggregationStrategy,
        Integer recentN) {
}
