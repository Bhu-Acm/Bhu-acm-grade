package com.acmgrade.web.students.dto;

import com.acmgrade.domain.shared.enums.StudentStatus;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record StudentUpdateRequest(
        @NotBlank(message = "学号不能为空")
        @Size(max = 64, message = "学号长度不能超过 64")
        String studentNo,

        @NotBlank(message = "姓名不能为空")
        @Size(max = 64, message = "姓名长度不能超过 64")
        String name,

        @Size(max = 128, message = "班级长度不能超过 128")
        String className,

        @Size(max = 64, message = "年级长度不能超过 64")
        String grade,

        @Size(max = 32, message = "手机号长度不能超过 32")
        String phone,

        @Email(message = "邮箱格式不正确")
        @Size(max = 128, message = "邮箱长度不能超过 128")
        String email,

        @Size(max = 128, message = "Codeforces Handle 长度不能超过 128")
        String codeforcesHandle,

        @Size(max = 64, message = "Codeforces 用户ID长度不能超过 64")
        String codeforcesUserId,

        @Size(max = 128, message = "NowCoder Handle 长度不能超过 128")
        String nowcoderHandle,

        @Size(max = 64, message = "NowCoder 用户ID长度不能超过 64")
        String nowcoderUserId,

        @NotNull(message = "状态不能为空")
        StudentStatus status) {
}
