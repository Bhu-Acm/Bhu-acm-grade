package com.acmgrade.web.sync.dto;

import com.acmgrade.domain.shared.enums.PlatformSyncStatus;
import com.acmgrade.domain.shared.enums.PlatformType;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record PlatformSyncLogQueryRequest(
        @Min(value = 0, message = "页码不能小于 0")
        int page,

        @Min(value = 1, message = "每页大小不能小于 1")
        @Max(value = 100, message = "每页大小不能大于 100")
        int size,

        PlatformType platform,

        PlatformSyncStatus status) {
}
