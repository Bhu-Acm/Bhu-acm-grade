package com.acmgrade.web.students.dto;

import jakarta.validation.constraints.Size;

public record StudentPlatformProfileUpdateRequest(
        @Size(max = 128, message = "Codeforces Handle 长度不能超过 128")
        String codeforcesHandle,

        @Size(max = 64, message = "Codeforces 用户ID长度不能超过 64")
        String codeforcesUserId,

        @Size(max = 128, message = "NowCoder Handle 长度不能超过 128")
        String nowcoderHandle,

        @Size(max = 64, message = "NowCoder 用户ID长度不能超过 64")
        String nowcoderUserId) {
}
