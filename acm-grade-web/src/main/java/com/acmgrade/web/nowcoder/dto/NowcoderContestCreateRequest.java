package com.acmgrade.web.nowcoder.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record NowcoderContestCreateRequest(
        @NotBlank(message = "比赛名称不能为空")
        @Size(max = 128, message = "比赛名称长度不能超过 128")
        String name,

        @NotNull(message = "比赛日期不能为空")
        LocalDate contestDate,

        Long paperId,

        @NotNull(message = "参赛人数不能为空")
        @Min(value = 1, message = "参赛人数必须大于 0")
        Integer participantCount,

        @Size(max = 512, message = "来源链接长度不能超过 512")
        String sourceUrl) {
}
