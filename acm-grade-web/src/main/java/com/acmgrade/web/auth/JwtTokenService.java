package com.acmgrade.web.auth;

public interface JwtTokenService {

    TokenPair issueTokenPair(UserPrincipal principal);

    TokenPair refreshAccessToken(String refreshToken);

    JwtTokenClaims parseAccessToken(String token);

    JwtTokenClaims parseRefreshToken(String token);

    UserPrincipal toPrincipal(String token);

    record TokenPair(
            String accessToken,
            String refreshToken,
            long accessTokenExpiresInSeconds,
            long refreshTokenExpiresInSeconds) {
    }
}
