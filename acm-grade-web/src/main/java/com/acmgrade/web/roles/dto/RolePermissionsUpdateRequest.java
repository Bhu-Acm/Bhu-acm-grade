package com.acmgrade.web.roles.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotBlank;
import java.util.List;

public record RolePermissionsUpdateRequest(
        @NotEmpty(message = "权限编码不能为空")
        List<@NotBlank(message = "权限编码不能为空") String> permissionCodes) {
}

