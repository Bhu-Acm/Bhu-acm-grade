package com.acmgrade.web.auth;

import com.acmgrade.common.exception.TokenExpiredAppException;
import com.acmgrade.common.exception.TokenInvalidAppException;
import com.acmgrade.infra.config.AcmGradeProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class JwtTokenServiceImpl implements JwtTokenService {

    private final Key accessKey;
    private final Key refreshKey;
    private final long accessExpiresInSeconds;
    private final long refreshExpiresInSeconds;

    public JwtTokenServiceImpl(AcmGradeProperties properties) {
        this.accessKey = buildKey(properties.getJwt().getAccessSecret());
        this.refreshKey = buildKey(properties.getJwt().getRefreshSecret());
        this.accessExpiresInSeconds = properties.getJwt().getAccessExpiresIn();
        this.refreshExpiresInSeconds = properties.getJwt().getRefreshExpiresIn();
    }

    @Override
    public TokenPair issueTokenPair(UserPrincipal principal) {
        Instant now = Instant.now();
        String accessToken = buildToken(principal, "ACCESS", now, now.plusSeconds(accessExpiresInSeconds), accessKey);
        String refreshToken = buildToken(principal, "REFRESH", now, now.plusSeconds(refreshExpiresInSeconds), refreshKey);
        return new TokenPair(accessToken, refreshToken, accessExpiresInSeconds, refreshExpiresInSeconds);
    }

    @Override
    public TokenPair refreshAccessToken(String refreshToken) {
        JwtTokenClaims claims = parseRefreshToken(refreshToken);
        if (!"REFRESH".equals(claims.tokenType())) {
            throw new TokenInvalidAppException();
        }
        UserPrincipal principal = new UserPrincipal(
                claims.userId(),
                claims.username(),
                "",
                claims.displayName(),
                claims.roles(),
                claims.permissions(),
                true);
        String newAccessToken = buildToken(principal, "ACCESS", Instant.now(), Instant.now().plusSeconds(accessExpiresInSeconds), accessKey);
        return new TokenPair(newAccessToken, refreshToken, accessExpiresInSeconds, refreshExpiresInSeconds);
    }

    @Override
    public JwtTokenClaims parseAccessToken(String token) {
        Claims claims = parseClaimsWithKey(token, accessKey);
        return new JwtTokenClaims(
                claims.get("tokenType", String.class),
                claims.get("userId", String.class),
                claims.getSubject(),
                claims.get("displayName", String.class),
                readRoles(claims),
                readStringList(claims, "permissions"),
                claims.getIssuedAt().toInstant(),
                claims.getExpiration().toInstant());
    }

    @Override
    public JwtTokenClaims parseRefreshToken(String token) {
        Claims claims = parseClaimsWithKey(token, refreshKey);
        return new JwtTokenClaims(
                claims.get("tokenType", String.class),
                claims.get("userId", String.class),
                claims.getSubject(),
                claims.get("displayName", String.class),
                readRoles(claims),
                readStringList(claims, "permissions"),
                claims.getIssuedAt().toInstant(),
                claims.getExpiration().toInstant());
    }

    @Override
    public UserPrincipal toPrincipal(String token) {
        JwtTokenClaims claims = parseAccessToken(token);
        if (!"ACCESS".equals(claims.tokenType())) {
            throw new TokenInvalidAppException();
        }
        return new UserPrincipal(
                claims.userId(),
                claims.username(),
                "",
                claims.displayName(),
                claims.roles(),
                claims.permissions(),
                true);
    }

    private String buildToken(UserPrincipal principal, String tokenType, Instant issuedAt, Instant expiration, Key key) {
        return Jwts.builder()
                .subject(principal.username())
                .issuedAt(Date.from(issuedAt))
                .expiration(Date.from(expiration))
                .claims(Map.of(
                        "tokenType", tokenType,
                        "userId", principal.userId(),
                        "displayName", principal.displayName(),
                        "roles", principal.roles(),
                        "permissions", principal.permissions()))
                .signWith(key)
                .compact();
    }

    private Claims parseClaimsWithKey(String token, Key key) {
        try {
            Jws<Claims> jws = Jwts.parser()
                    .verifyWith((javax.crypto.SecretKey) key)
                    .build()
                    .parseSignedClaims(token);
            return jws.getPayload();
        } catch (ExpiredJwtException ex) {
            throw new TokenExpiredAppException();
        } catch (RuntimeException ex) {
            throw new TokenInvalidAppException();
        }
    }

    @SuppressWarnings("unchecked")
    private List<String> readRoles(Claims claims) {
        return readStringList(claims, "roles");
    }

    @SuppressWarnings("unchecked")
    private List<String> readStringList(Claims claims, String claimName) {
        Object value = claims.get(claimName);
        if (value instanceof List<?> list) {
            return list.stream().map(String::valueOf).collect(Collectors.toList());
        }
        return List.of();
    }

    private Key buildKey(String secret) {
        byte[] raw = secret == null ? new byte[0] : secret.getBytes(StandardCharsets.UTF_8);
        if (raw.length < 32) {
            raw = java.util.Arrays.copyOf(raw, 32);
        }
        return Keys.hmacShaKeyFor(raw);
    }
}
