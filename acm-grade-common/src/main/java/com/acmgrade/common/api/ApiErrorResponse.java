package com.acmgrade.common.api;

import com.acmgrade.common.exception.ErrorCode;
import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.Instant;

@JsonInclude(JsonInclude.Include.ALWAYS)
public record ApiErrorResponse(
        boolean success,
        Object data,
        String message,
        String code,
        Instant timestamp) {

    public static ApiErrorResponse of(ErrorCode errorCode) {
        return of(errorCode, errorCode.message(), null);
    }

    public static ApiErrorResponse of(ErrorCode errorCode, String message) {
        return of(errorCode, message, null);
    }

    public static ApiErrorResponse of(ErrorCode errorCode, String message, Object data) {
        return new ApiErrorResponse(false, data, message, errorCode.code(), Instant.now());
    }
}

