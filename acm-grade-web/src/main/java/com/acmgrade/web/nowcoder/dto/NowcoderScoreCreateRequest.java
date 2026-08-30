package com.acmgrade.web.nowcoder.dto;

import com.acmgrade.domain.shared.enums.PlatformDataSourceType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record NowcoderScoreCreateRequest(
        @NotNull(message = "学生ID不能为空")
        Long studentId,

        @Min(value = 1, message = "排名必须大于 0")
        Integer rank,

        @Min(value = 0, message = "解题数不能小于 0")
        Integer solvedCount,

        @NotNull(message = "来源不能为空")
        PlatformDataSourceType source,

        Boolean manualOverride,

        String rawData,

        @Size(max = 512, message = "覆盖原因长度不能超过 512")
        String overrideReason,

        @Size(max = 128, message = "更新人长度不能超过 128")
        String updatedBy,

        @Size(max = 512, message = "备注长度不能超过 512")
        String remark) {
}
