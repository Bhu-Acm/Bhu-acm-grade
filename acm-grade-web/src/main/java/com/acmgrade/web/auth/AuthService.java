package com.acmgrade.web.auth;

import com.acmgrade.web.auth.dto.AuthTokensResponse;
import com.acmgrade.web.auth.dto.CurrentUserResponse;
import com.acmgrade.web.auth.dto.LoginRequest;
import com.acmgrade.web.auth.dto.RefreshTokenRequest;
import org.springframework.security.core.Authentication;

public interface AuthService {

    AuthTokensResponse login(LoginRequest request);

    AuthTokensResponse refresh(RefreshTokenRequest request);

    CurrentUserResponse currentUser(Authentication authentication);

    void logout();
}
