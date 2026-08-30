package com.acmgrade.web.users.dto;

import com.acmgrade.domain.shared.enums.UserStatus;
import jakarta.validation.constraints.NotNull;

public record UserStatusUpdateRequest(
        @NotNull(message = "状态不能为空")
        UserStatus status) {
}

