package com.acmgrade.web.roles.dto;

import java.util.List;

public record RoleResponse(
        Long id,
        String code,
        String name,
        String description,
        boolean enabled,
        List<String> permissionCodes) {
}

