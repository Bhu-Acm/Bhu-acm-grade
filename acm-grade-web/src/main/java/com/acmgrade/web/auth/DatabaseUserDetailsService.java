package com.acmgrade.web.auth;

import com.acmgrade.common.security.AuthenticatedUser;
import com.acmgrade.infra.persistence.service.UserAccountService;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;

@Service
public class DatabaseUserDetailsService implements UserDetailsService {

    private final UserAccountService userAccountService;

    public DatabaseUserDetailsService(UserAccountService userAccountService) {
        this.userAccountService = userAccountService;
    }

    @Override
    public UserPrincipal loadUserByUsername(String username) {
        AuthenticatedUser user = userAccountService.loadUserByUsername(username);
        return new UserPrincipal(
                user.userId(),
                user.username(),
                user.passwordHash(),
                user.displayName(),
                user.roles(),
                user.permissions(),
                user.enabled());
    }
}
