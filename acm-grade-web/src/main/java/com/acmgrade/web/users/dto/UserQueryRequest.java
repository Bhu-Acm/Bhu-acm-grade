package com.acmgrade.web.users.dto;

import com.acmgrade.domain.shared.enums.UserStatus;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.format.annotation.DateTimeFormat;

public record UserQueryRequest(
        @Min(value = 0, message = "页码不能小于 0")
        int page,

        @Min(value = 1, message = "每页大小不能小于 1")
        @Max(value = 100, message = "每页大小不能大于 100")
        int size,

        String keyword,

        UserStatus status,

        String roleCode) {
}

