package com.acmgrade.web.auth.dto;

import java.time.Instant;
import java.util.List;

public record AuthTokensResponse(
        String accessToken,
        String refreshToken,
        String tokenType,
        long accessTokenExpiresInSeconds,
        long refreshTokenExpiresInSeconds,
        AuthUserResponse user) {

    public record AuthUserResponse(
            String userId,
            String username,
            String displayName,
            List<String> roles,
            List<String> permissions,
            boolean enabled,
            Instant lastLoginAt) {
    }
}
