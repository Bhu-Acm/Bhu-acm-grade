package com.acmgrade.domain.shared.enums;

public enum PermissionCode {
    AUTH_ME("auth:me", "查看当前登录用户"),
    USER_READ("user:read", "查看用户"),
    USER_WRITE("user:write", "管理用户"),
    ROLE_READ("role:read", "查看角色"),
    ROLE_WRITE("role:write", "管理角色"),
    PERMISSION_READ("permission:read", "查看权限"),
    PERMISSION_WRITE("permission:write", "管理权限"),
    AUDIT_READ("audit:read", "查看审计日志"),
    DASHBOARD_VIEW("dashboard:view", "查看仪表盘"),
    STUDENT_READ("student:read", "查看学生"),
    STUDENT_WRITE("student:write", "管理学生"),
    PERIOD_READ("period:read", "查看考核周期"),
    PERIOD_WRITE("period:write", "管理考核周期"),
    ATTENDANCE_READ("attendance:read", "查看考勤"),
    ATTENDANCE_WRITE("attendance:write", "管理考勤"),
    NOWCODER_READ("nowcoder:read", "查看牛客"),
    NOWCODER_WRITE("nowcoder:write", "管理牛客"),
    CODEFORCES_READ("codeforces:read", "查看 Codeforces"),
    CODEFORCES_WRITE("codeforces:write", "管理 Codeforces"),
    SYNC_WRITE("sync:write", "同步平台数据"),
    SCORE_READ("score:read", "查看评分"),
    SCORE_WRITE("score:write", "管理评分"),
    RULE_READ("rule:read", "查看评分规则"),
    RULE_WRITE("rule:write", "管理评分规则"),
    IMPORT_WRITE("import:write", "管理导入"),
    REPORT_READ("report:read", "查看报表");

    private final String code;
    private final String description;

    PermissionCode(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public String code() {
        return code;
    }

    public String description() {
        return description;
    }
}
