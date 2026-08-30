package com.acmgrade.web.auth;

import com.acmgrade.common.exception.AuthenticationFailedException;
import com.acmgrade.infra.persistence.service.UserAccountService;
import com.acmgrade.web.auth.dto.AuthTokensResponse;
import com.acmgrade.web.auth.dto.CurrentUserResponse;
import com.acmgrade.web.auth.dto.LoginRequest;
import com.acmgrade.web.auth.dto.RefreshTokenRequest;
import java.time.Instant;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenService jwtTokenService;
    private final UserAccountService userAccountService;

    public AuthServiceImpl(AuthenticationManager authenticationManager,
                           JwtTokenService jwtTokenService,
                           UserAccountService userAccountService) {
        this.authenticationManager = authenticationManager;
        this.jwtTokenService = jwtTokenService;
        this.userAccountService = userAccountService;
    }

    @Override
    public AuthTokensResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password()));
        if (!(authentication.getPrincipal() instanceof UserPrincipal principal)) {
            throw new AuthenticationFailedException();
        }
        userAccountService.recordLoginSuccess(principal.username(), Instant.now());
        JwtTokenService.TokenPair tokenPair = jwtTokenService.issueTokenPair(principal);
        return toResponse(principal, tokenPair, Instant.now());
    }

    @Override
    public AuthTokensResponse refresh(RefreshTokenRequest request) {
        JwtTokenService.TokenPair tokenPair = jwtTokenService.refreshAccessToken(request.refreshToken());
        UserPrincipal principal = jwtTokenService.toPrincipal(tokenPair.accessToken());
        return toResponse(principal, tokenPair, Instant.now());
    }

    @Override
    public CurrentUserResponse currentUser(Authentication authentication) {
        if (authentication == null || !(authentication.getPrincipal() instanceof UserPrincipal principal)) {
            throw new AuthenticationFailedException();
        }
        return new CurrentUserResponse(
                principal.userId(),
                principal.username(),
                principal.displayName(),
                principal.roles(),
                principal.permissions(),
                principal.enabled());
    }

    @Override
    public void logout() {
    }

    private AuthTokensResponse toResponse(UserPrincipal principal, JwtTokenService.TokenPair tokenPair, Instant lastLoginAt) {
        return new AuthTokensResponse(
                tokenPair.accessToken(),
                tokenPair.refreshToken(),
                "Bearer",
                tokenPair.accessTokenExpiresInSeconds(),
                tokenPair.refreshTokenExpiresInSeconds(),
                new AuthTokensResponse.AuthUserResponse(
                        principal.userId(),
                        principal.username(),
                        principal.displayName(),
                        principal.roles(),
                        principal.permissions(),
                        principal.enabled(),
                        lastLoginAt));
    }
}
