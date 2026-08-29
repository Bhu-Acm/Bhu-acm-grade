package com.acmgrade.common.exception;

import org.springframework.http.HttpStatus;

public enum ErrorCode {

    OK("OK", "成功", HttpStatus.OK),
    VALIDATION_ERROR("VALIDATION_ERROR", "参数校验失败", HttpStatus.BAD_REQUEST),
    REQUEST_BODY_INVALID("REQUEST_BODY_INVALID", "请求体格式错误", HttpStatus.BAD_REQUEST),
    BUSINESS_ERROR("BUSINESS_ERROR", "业务处理失败", HttpStatus.BAD_REQUEST),
    AUTHENTICATION_REQUIRED("AUTHENTICATION_REQUIRED", "未登录或登录已过期", HttpStatus.UNAUTHORIZED),
    AUTHENTICATION_FAILED("AUTHENTICATION_FAILED", "用户名或密码错误", HttpStatus.UNAUTHORIZED),
    TOKEN_INVALID("TOKEN_INVALID", "令牌无效", HttpStatus.UNAUTHORIZED),
    TOKEN_EXPIRED("TOKEN_EXPIRED", "令牌已过期", HttpStatus.UNAUTHORIZED),
    ACCESS_DENIED("ACCESS_DENIED", "无权限访问该资源", HttpStatus.FORBIDDEN),
    USER_NOT_FOUND("USER_NOT_FOUND", "用户不存在", HttpStatus.NOT_FOUND),
    USER_DISABLED("USER_DISABLED", "用户已停用", HttpStatus.FORBIDDEN),
    INTERNAL_ERROR("INTERNAL_ERROR", "系统内部错误", HttpStatus.INTERNAL_SERVER_ERROR);

    private final String code;
    private final String message;
    private final HttpStatus httpStatus;

    ErrorCode(String code, String message, HttpStatus httpStatus) {
        this.code = code;
        this.message = message;
        this.httpStatus = httpStatus;
    }

    public String code() {
        return code;
    }

    public String message() {
        return message;
    }

    public HttpStatus httpStatus() {
        return httpStatus;
    }
}

