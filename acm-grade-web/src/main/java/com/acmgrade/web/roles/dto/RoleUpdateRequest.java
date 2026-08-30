package com.acmgrade.web.roles.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RoleUpdateRequest(
        @NotBlank(message = "角色名称不能为空")
        @Size(min = 2, max = 128, message = "角色名称长度必须在 2 到 128 之间")
        String name,

        String description,

        boolean enabled) {
}

