package com.acmgrade.infra.persistence.service;

import com.acmgrade.common.exception.UserDisabledException;
import com.acmgrade.common.exception.UserNotFoundException;
import com.acmgrade.domain.shared.enums.UserStatus;
import com.acmgrade.common.security.AuthenticatedUser;
import com.acmgrade.infra.persistence.entity.UserEntity;
import com.acmgrade.infra.persistence.repository.UserRepository;
import java.time.Instant;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserAccountServiceImpl implements UserAccountService {

    private final UserRepository userRepository;

    public UserAccountServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public AuthenticatedUser loadUserByUsername(String username) {
        UserEntity user = userRepository.findByUsername(username)
                .orElseThrow(UserNotFoundException::new);
        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new UserDisabledException();
        }
        return new AuthenticatedUser(
                String.valueOf(user.getId()),
                user.getUsername(),
                user.getPasswordHash(),
                user.getUsername(),
                user.getRoles().stream().map(role -> role.getCode()).toList(),
                user.getRoles().stream()
                        .flatMap(role -> role.getPermissions().stream())
                        .map(permission -> permission.getCode())
                        .distinct()
                        .toList(),
                true);
    }

    @Override
    @Transactional
    public void recordLoginSuccess(String username, Instant lastLoginAt) {
        UserEntity user = userRepository.findByUsername(username)
                .orElseThrow(UserNotFoundException::new);
        user.setLastLoginAt(lastLoginAt);
        userRepository.save(user);
    }
}
