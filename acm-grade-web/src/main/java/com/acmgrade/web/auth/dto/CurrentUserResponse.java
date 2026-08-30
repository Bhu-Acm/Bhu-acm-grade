package com.acmgrade.web.auth.dto;

import java.util.List;

public record CurrentUserResponse(
        String userId,
        String username,
        String displayName,
        List<String> roles,
        List<String> permissions,
        boolean enabled) {
}
