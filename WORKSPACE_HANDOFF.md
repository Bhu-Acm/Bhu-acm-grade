# 工作交接文档

## 当前状态

- 阶段 1-3 已完成并可运行。
- 阶段 4 已启动，当前仅完成了权限种子更新。
- 已更新 `UserAccountInitializer`，为 `SUPER_ADMIN` 和 `COACH` 补齐：
  - `student:read/write`
  - `period:read/write`
  - `attendance:read/write`

## 已确认的结构

- `acm-grade-domain`
  - 已有 `StudentStatus`、`ExamPeriodStatus`、`PermissionCode`
- `acm-grade-infra`
  - 已有实体：
    - `StudentEntity`
    - `ExamPeriodEntity`
    - `AttendanceRecordEntity`
  - 已有仓储：
    - `StudentRepository`
    - `ExamPeriodRepository`
    - `AttendanceRecordRepository`
  - 已有迁移：
    - `V3__students_periods_attendance_schema.sql`
- `acm-grade-web`
  - 已有统一响应、异常处理、JWT、安全链路、审计日志、用户/角色模块

## 下一步要做

1. 补学生模块 DTO / Service / Controller / 测试。
2. 补考核周期模块 DTO / Service / Controller / 测试。
3. 补考勤模块 DTO / Service / Controller / 测试。
4. 全部接口接入后端权限与审计日志。
5. 跑 `mvn test` 并修复问题。

## 关键约束

- 所有业务逻辑放在 Service / Domain 层。
- Controller 只负责参数接收和响应。
- 所有输入必须走 DTO + Bean Validation。
- 权限必须在后端完成。
- 全程保持首页、健康检查、登录认证和用户/角色模块可用。

## 建议优先检查的文件

- `acm-grade-infra/src/main/java/com/acmgrade/infra/persistence/service/UserAccountInitializer.java`
- `acm-grade-web/src/main/java/com/acmgrade/web/users/UserController.java`
- `acm-grade-web/src/main/java/com/acmgrade/web/roles/RoleController.java`
- `acm-grade-web/src/main/java/com/acmgrade/web/config/SecurityConfiguration.java`
- `acm-grade-web/src/main/java/com/acmgrade/web/api/GlobalExceptionHandler.java`

