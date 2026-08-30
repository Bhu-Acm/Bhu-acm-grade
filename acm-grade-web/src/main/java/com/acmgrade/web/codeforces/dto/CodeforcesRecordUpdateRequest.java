package com.acmgrade.web.codeforces.dto;

import com.acmgrade.domain.shared.enums.PlatformDataSourceType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CodeforcesRecordUpdateRequest(
        @NotNull(message = "学生ID不能为空")
        Long studentId,

        @Min(value = 0, message = "总解题数不能小于 0")
        Integer totalSolved,

        @Size(max = 4000, message = "难度统计长度不能超过 4000")
        String difficultyStats,

        Integer rating,

        Integer maxRating,

        Integer contestCount,

        @NotNull(message = "来源不能为空")
        PlatformDataSourceType source,

        Boolean manualOverride,

        @Size(max = 512, message = "覆盖原因长度不能超过 512")
        String overrideReason,

        @Size(max = 128, message = "更新人长度不能超过 128")
        String updatedBy,

        @Size(max = 4000, message = "原始数据长度不能超过 4000")
        String rawData) {
}
