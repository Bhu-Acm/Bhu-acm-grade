package com.acmgrade.web.imports.dto;

import jakarta.validation.constraints.NotBlank;

public record ImportConfirmRequest(
        @NotBlank(message = "预览令牌不能为空")
        String previewToken) {
}
