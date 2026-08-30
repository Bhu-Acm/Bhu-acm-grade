package com.acmgrade.infra.persistence.service;

import com.acmgrade.common.security.AuthenticatedUser;
import java.time.Instant;

public interface UserAccountService {

    AuthenticatedUser loadUserByUsername(String username);

    void recordLoginSuccess(String username, Instant lastLoginAt);
}
