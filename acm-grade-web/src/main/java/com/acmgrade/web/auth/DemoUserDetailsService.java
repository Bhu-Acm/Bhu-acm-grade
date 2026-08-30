package com.acmgrade.web.auth;

import com.acmgrade.common.exception.UserDisabledException;
import com.acmgrade.common.exception.UserNotFoundException;
import java.util.List;
import java.util.Objects;
import org.springframework.security.core.userdetails.UserDetailsService;

@Deprecated
public class DemoUserDetailsService implements UserDetailsService {

    private final List<UserPrincipal> users;

    public DemoUserDetailsService() {
        this.users = List.of();
    }

    @Override
    public UserPrincipal loadUserByUsername(String username) {
        UserPrincipal user = users.stream()
                .filter(item -> Objects.equals(item.username(), username))
                .findFirst()
                .orElseThrow(UserNotFoundException::new);
        if (!user.enabled()) {
            throw new UserDisabledException();
        }
        return user;
    }
}
