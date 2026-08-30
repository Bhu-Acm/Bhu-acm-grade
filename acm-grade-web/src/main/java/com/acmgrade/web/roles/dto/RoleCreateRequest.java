package com.acmgrade.web.roles.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.List;

public record RoleCreateRequest(
        @NotBlank(message = "角色编码不能为空")
        @Size(min = 2, max = 64, message = "角色编码长度必须在 2 到 64 之间")
        String code,

        @NotBlank(message = "角色名称不能为空")
        @Size(min = 2, max = 128, message = "角色名称长度必须在 2 到 128 之间")
        String name,

        String description,

        boolean enabled,

        List<@NotBlank(message = "权限编码不能为空") String> permissionCodes) {
}

