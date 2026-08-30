package com.acmgrade.web.scoring.dto;

import com.acmgrade.domain.shared.enums.MissingDataPolicy;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ScoringRuleVersionCreateRequest(
        @NotBlank(message = "版本号不能为空")
        @Size(max = 64, message = "版本号长度不能超过 64")
        String version,

        @NotBlank(message = "名称不能为空")
        @Size(max = 128, message = "名称长度不能超过 128")
        String name,

        @NotBlank(message = "权重配置不能为空")
        String weightsJson,

        @NotBlank(message = "考勤配置不能为空")
        String attendanceConfigJson,

        @NotBlank(message = "牛客配置不能为空")
        String nowcoderConfigJson,

        @NotBlank(message = "Codeforces 配置不能为空")
        String codeforcesConfigJson,

        @NotBlank(message = "等级配置不能为空")
        String levelsJson,

        @NotNull(message = "缺失数据策略不能为空")
        MissingDataPolicy missingDataPolicy) {
}
