package com.acmgrade.web.users.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotBlank;
import java.util.List;

public record UserRolesUpdateRequest(
        @NotEmpty(message = "角色编码不能为空")
        List<@NotBlank(message = "角色编码不能为空") String> roleCodes) {
}

