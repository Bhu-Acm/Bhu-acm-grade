package com.acmgrade.common.exception;

public enum ErrorCode {

    OK("OK", "成功", 200),
    VALIDATION_ERROR("VALIDATION_ERROR", "参数校验失败", 400),
    REQUEST_BODY_INVALID("REQUEST_BODY_INVALID", "请求体格式错误", 400),
    BUSINESS_ERROR("BUSINESS_ERROR", "业务处理失败", 400),
    AUTHENTICATION_REQUIRED("AUTHENTICATION_REQUIRED", "未登录或登录已过期", 401),
    AUTHENTICATION_FAILED("AUTHENTICATION_FAILED", "用户名或密码错误", 401),
    TOKEN_INVALID("TOKEN_INVALID", "令牌无效", 401),
    TOKEN_EXPIRED("TOKEN_EXPIRED", "令牌已过期", 401),
    ACCESS_DENIED("ACCESS_DENIED", "无权限访问该资源", 403),
    USER_NOT_FOUND("USER_NOT_FOUND", "用户不存在", 404),
    USER_ALREADY_EXISTS("USER_ALREADY_EXISTS", "用户已存在", 409),
    USER_DISABLED("USER_DISABLED", "用户已停用", 403),
    ROLE_NOT_FOUND("ROLE_NOT_FOUND", "角色不存在", 404),
    ROLE_ALREADY_EXISTS("ROLE_ALREADY_EXISTS", "角色已存在", 409),
    ROLE_IN_USE("ROLE_IN_USE", "角色正在被使用", 409),
    PERMISSION_NOT_FOUND("PERMISSION_NOT_FOUND", "权限不存在", 404),
    STUDENT_NOT_FOUND("STUDENT_NOT_FOUND", "学生不存在", 404),
    STUDENT_ALREADY_EXISTS("STUDENT_ALREADY_EXISTS", "学生已存在", 409),
    PERIOD_NOT_FOUND("PERIOD_NOT_FOUND", "考核周期不存在", 404),
    PERIOD_ALREADY_EXISTS("PERIOD_ALREADY_EXISTS", "考核周期已存在", 409),
    PERIOD_INVALID_DATE_RANGE("PERIOD_INVALID_DATE_RANGE", "考核周期日期范围不正确", 400),
    PERIOD_STATUS_INVALID("PERIOD_STATUS_INVALID", "考核周期状态不合法", 400),
    PERIOD_LOCKED("PERIOD_LOCKED", "已关闭的考核周期不可修改", 409),
    ATTENDANCE_NOT_FOUND("ATTENDANCE_NOT_FOUND", "考勤记录不存在", 404),
    ATTENDANCE_ALREADY_EXISTS("ATTENDANCE_ALREADY_EXISTS", "考勤记录已存在", 409),
    ATTENDANCE_INVALID_DATA("ATTENDANCE_INVALID_DATA", "考勤数据不合法", 400),
    NOWCODER_NOT_FOUND("NOWCODER_NOT_FOUND", "牛客记录不存在", 404),
    NOWCODER_ALREADY_EXISTS("NOWCODER_ALREADY_EXISTS", "牛客记录已存在", 409),
    CODEFORCES_NOT_FOUND("CODEFORCES_NOT_FOUND", "Codeforces 记录不存在", 404),
    CODEFORCES_ALREADY_EXISTS("CODEFORCES_ALREADY_EXISTS", "Codeforces 记录已存在", 409),
    SCORING_RULE_INVALID("SCORING_RULE_INVALID", "评分规则不合法", 400),
    SCORING_RULE_NOT_FOUND("SCORING_RULE_NOT_FOUND", "评分规则不存在", 404),
    SCORE_SNAPSHOT_NOT_FOUND("SCORE_SNAPSHOT_NOT_FOUND", "评分快照不存在", 404),
    PLATFORM_SYNC_LOG_NOT_FOUND("PLATFORM_SYNC_LOG_NOT_FOUND", "同步日志不存在", 404),
    IMPORT_PREVIEW_NOT_FOUND("IMPORT_PREVIEW_NOT_FOUND", "导入预览不存在", 404),
    FILE_TYPE_INVALID("FILE_TYPE_INVALID", "文件类型不支持", 400),
    FILE_TOO_LARGE("FILE_TOO_LARGE", "文件过大", 400),
    INTERNAL_ERROR("INTERNAL_ERROR", "系统内部错误", 500);

    private final String code;
    private final String message;
    private final int statusCode;

    ErrorCode(String code, String message, int statusCode) {
        this.code = code;
        this.message = message;
        this.statusCode = statusCode;
    }

    public String code() {
        return code;
    }

    public String message() {
        return message;
    }

    public int statusCode() {
        return statusCode;
    }
}
