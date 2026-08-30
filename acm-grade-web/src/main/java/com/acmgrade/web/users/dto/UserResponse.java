package com.acmgrade.web.users.dto;

import com.acmgrade.domain.shared.enums.UserStatus;
import java.time.Instant;
import java.util.List;

public record UserResponse(
        Long id,
        String username,
        Long studentId,
        UserStatus status,
        List<String> roleCodes,
        List<String> permissionCodes,
        Instant lastLoginAt) {
}

