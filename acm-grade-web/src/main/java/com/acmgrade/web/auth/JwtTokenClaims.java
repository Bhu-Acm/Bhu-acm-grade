package com.acmgrade.web.auth;

import java.time.Instant;
import java.util.List;

public record JwtTokenClaims(
        String tokenType,
        String userId,
        String username,
        String displayName,
        List<String> roles,
        List<String> permissions,
        Instant issuedAt,
        Instant expiration) {
}
