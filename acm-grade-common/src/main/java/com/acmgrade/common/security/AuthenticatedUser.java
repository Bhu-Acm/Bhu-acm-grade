package com.acmgrade.common.security;

import java.util.List;

public record AuthenticatedUser(
        String userId,
        String username,
        String passwordHash,
        String displayName,
        List<String> roles,
        List<String> permissions,
        boolean enabled) {
}
