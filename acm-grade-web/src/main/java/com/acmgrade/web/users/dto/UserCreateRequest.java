package com.acmgrade.web.users.dto;

import com.acmgrade.domain.shared.enums.UserStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

public record UserCreateRequest(
        @NotBlank(message = "用户名不能为空")
        @Size(min = 3, max = 64, message = "用户名长度必须在 3 到 64 之间")
        String username,

        @NotBlank(message = "密码不能为空")
        @Size(min = 8, max = 128, message = "密码长度必须在 8 到 128 之间")
        String password,

        Long studentId,

        @NotNull(message = "状态不能为空")
        UserStatus status,

        List<@NotBlank(message = "角色编码不能为空") String> roleCodes) {
}

