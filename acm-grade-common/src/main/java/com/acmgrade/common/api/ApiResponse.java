package com.acmgrade.common.api;

import com.acmgrade.common.exception.ErrorCode;
import java.time.Instant;

public record ApiResponse<T>(
        boolean success,
        T data,
        String message,
        String code,
        Instant timestamp) {

    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(true, data, null, ErrorCode.OK.code(), Instant.now());
    }

    public static <T> ApiResponse<T> success(T data, String message) {
        return new ApiResponse<>(true, data, message, ErrorCode.OK.code(), Instant.now());
    }
}
