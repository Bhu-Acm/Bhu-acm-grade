# ACM 新生综合能力评分系统 Java 需求与架构说明

## 1. 文档目标

本文是给 AI 直接读取并生成代码的唯一需求依据。目标是开发一个面向 ACM 新生培养的综合评分系统，用于统一管理学生信息、考核周期、考勤、牛客成绩、Codeforces 成绩、评分规则版本、导入导出、同步任务、统计报表和审计日志。

系统必须支持历史可追溯、规则可版本化、数据可复算、权限可控、结构可扩展，并且后续新增评分维度时尽量只新增模块或策略，不改核心流程。

## 2. 技术栈

必须按 README 统一为 Java 后端 + 独立 Vue 前端，不使用 Thymeleaf 页面。

后端：

- Java 21
- Spring Boot 3.x
- Spring MVC
- Spring Security
- Spring Validation
- Spring Data JPA 或 MyBatis Plus，二选一且全项目统一
- PostgreSQL
- Redis
- Quartz 或 Spring Scheduling
- Apache POI
- Jackson
- Lombok
- MapStruct
- JWT
- Swagger / OpenAPI
- JUnit 5
- Mockito
- Testcontainers
- Docker Compose

前端：

- Vue 3
- Vite
- 独立部署
- 通过 REST API 与后端交互

推荐采用单体分层架构 + 多模块 Maven 工程，不要拆成微服务。

## 3. 设计原则

- Controller 只做参数接收、校验、权限判断和调用，不写业务规则。
- 评分公式必须放在独立的领域服务或策略类中，禁止写死在页面或 Controller。
- 所有平台同步、导入导出、评分计算都要可追踪、可重放、可审计。
- 新增评分项时优先通过新增策略、配置和页面展示扩展，禁止大范围改动旧代码。
- 金额、分数、权重、比例全部使用 `BigDecimal`。
- 时间统一存 UTC，页面按 `Asia/Shanghai` 显示。

## 4. 角色与权限

### SUPER_ADMIN

- 管理用户、角色、权限
- 管理评分规则版本
- 管理考核周期
- 管理全部学生和全部成绩
- 查看审计日志
- 触发全量重算
- 手动覆盖平台数据
- 触发平台同步任务

### COACH

- 查看和维护学生信息
- 录入和修改考勤
- 录入牛客成绩
- 录入或发起 Codeforces 同步
- 导入导出 Excel
- 查看统计报表
- 执行评分预览

### STUDENT

- 查看本人信息
- 查看本人各项分数
- 查看当前等级
- 查看历史等级变化

所有接口必须做后端权限校验，不能只依赖前端隐藏按钮。

## 5. 核心业务对象

### users

- `id`
- `username`
- `passwordHash`
- `role`
- `studentId`
- `status`
- `lastLoginAt`
- `createdAt`
- `updatedAt`

### students

- `id`
- `studentNo`
- `name`
- `className`
- `grade`
- `phone`
- `email`
- `codeforcesHandle`
- `codeforcesUserId`
- `nowcoderHandle`
- `nowcoderUserId`
- `status`
- `createdAt`
- `updatedAt`

### exam_periods

- `id`
- `name`
- `startDate`
- `endDate`
- `status`: `DRAFT | ACTIVE | CLOSED`
- `ruleVersionId`
- `createdAt`
- `updatedAt`

已关闭周期不可直接修改原始数据。

### attendance_records

- `id`
- `periodId`
- `studentId`
- `requiredCount`
- `presentCount`
- `lateCount`
- `leaveCount`
- `absentCount`
- `remark`
- `createdAt`
- `updatedAt`

唯一约束：`(periodId, studentId)`

### nowcoder_contests

- `id`
- `periodId`
- `name`
- `contestDate`
- `participantCount`
- `sourceUrl`
- `createdAt`
- `updatedAt`

### nowcoder_scores

- `id`
- `contestId`
- `studentId`
- `rank`
- `solvedCount`
- `source`: `MANUAL | API | IMPORT`
- `isManualOverride`
- `rawData`
- `overrideReason`
- `updatedBy`
- `remark`
- `createdAt`
- `updatedAt`

唯一约束：`(contestId, studentId)`

### codeforces_records

- `id`
- `periodId`
- `studentId`
- `totalSolved`
- `difficultyStats`
- `rating`
- `maxRating`
- `contestCount`
- `source`: `MANUAL | API | IMPORT`
- `isManualOverride`
- `overrideReason`
- `updatedBy`
- `rawData`
- `createdAt`
- `updatedAt`

唯一约束：`(periodId, studentId)`

### platform_sync_logs

- `id`
- `studentId`
- `periodId`
- `platform`: `CODEFORCES | NOWCODER`
- `identifier`
- `status`: `PENDING | RUNNING | SUCCESS | FAILED`
- `requestedBy`
- `errorMessage`
- `rawResponse`
- `startedAt`
- `finishedAt`
- `createdAt`

### scoring_rule_versions

- `id`
- `version`
- `name`
- `status`: `DRAFT | PUBLISHED | ARCHIVED`
- `weights`
- `attendanceConfig`
- `nowcoderConfig`
- `codeforcesConfig`
- `levels`
- `missingDataPolicy`: `ZERO | BLOCK`
- `publishedAt`
- `createdBy`
- `createdAt`

已发布规则不可原地修改，只能新建草稿版本。

### score_snapshots

- `id`
- `periodId`
- `studentId`
- `ruleVersionId`
- `attendanceScore`
- `nowcoderScore`
- `codeforcesScore`
- `totalScore`
- `level`
- `rank`
- `status`: `COMPLETE | INCOMPLETE | ERROR`
- `details`
- `calculatedAt`

唯一约束：`(periodId, studentId, ruleVersionId)`

### audit_logs

- `id`
- `userId`
- `action`
- `module`
- `targetId`
- `beforeData`
- `afterData`
- `ipAddress`
- `createdAt`

## 6. 数据优先级与边界规则

- 平台数据来源按优先级处理：`MANUAL > IMPORT > API`。
- API 同步结果不得静默覆盖人工维护数据，覆盖必须显式确认并写审计日志。
- 导入数据重复时默认拒绝，不允许静默覆盖。
- 关闭的考核周期只能重新开启后再改。
- 任何关键变更都必须写审计日志。
- 缺失数据策略必须支持：
  - `ZERO`：按 0 计分，并标记 `INCOMPLETE`
  - `BLOCK`：禁止生成最终结果，只允许预览缺失提示

## 7. 评分规则

### 7.1 权重

默认权重：

- `attendance = 0.2`
- `nowcoder = 0.4`
- `codeforces = 0.4`

权重总和必须严格等于 `1`。

### 7.2 考勤分

- `attendanceRate = (presentCount + lateCount) / requiredCount * 100`
- 若 `requiredCount = 0`，使用 `zeroRequiredScore`
- `attendanceScore = attendanceRate - lateCount * lateDeduction - absentCount * absentDeduction`
- 最终分数必须 `clamp(0, 100)`

默认配置：

- `lateDeduction = 2`
- `absentDeduction = 10`
- `zeroRequiredScore = 100`

### 7.3 牛客分

单场成绩：

- `contestScore = (participantCount - rank + 1) / participantCount * 100`

多场聚合策略必须支持：

- `AVERAGE`
- `BEST`
- `RECENT_N`

当学生没有任何比赛成绩时，按 `missingDataPolicy` 处理。

### 7.4 Codeforces 分

数量分：

- `quantityScore = min(totalSolved / targetProblems * 100, 100)`
- 默认 `targetProblems = 100`

难度分：

- 按难度区间统计解题数并乘以系数
- 默认区间系数：
  - `800-1000 = 0.2`
  - `1100-1300 = 0.4`
  - `1400-1600 = 0.7`
  - `1700+ = 1.0`

总分：

- `codeforcesScore = quantityScore * 0.6 + difficultyScore * 0.4`

### 7.5 综合分

- `totalScore = attendanceScore * attendanceWeight + nowcoderScore * nowcoderWeight + codeforcesScore * codeforcesWeight`
- 所有运算使用 `BigDecimal`
- 最终结果保留两位小数

### 7.6 等级

默认等级：

- `S: [90, 100]`
- `A: [80, 90)`
- `B: [70, 80)`
- `C: [60, 70)`
- `D: [0, 60)`

区间采用左闭右开，`100` 属于 `S`。

## 8. 排名规则

- 排序优先级：
  - `totalScore` 降序
  - `codeforcesScore` 降序
  - `nowcoderScore` 降序
  - `attendanceScore` 降序
  - `studentNo` 升序
- 排名使用竞赛排名，出现并列时下一个名次跳号。
- 必须支持按以下条件筛选：
  - 考核周期
  - 班级
  - 等级
  - 分数区间
  - 学生姓名
  - 学号

## 9. 模块划分

建议包结构如下：

- `auth`
- `users`
- `students`
- `periods`
- `attendance`
- `nowcoder`
- `codeforces`
- `scoring`
- `imports`
- `reports`
- `audit`
- `health`

每个业务模块至少包含：

- `Controller`
- `DTO`
- `ApplicationService`
- `DomainService`
- `Repository`
- `Entity`
- `Unit Test`

### 9.1 评分引擎

必须独立抽象：

- `ScoreCalculatorService`
- `AttendanceScoreStrategy`
- `NowcoderScoreStrategy`
- `CodeforcesScoreStrategy`
- `LevelResolver`

新增评分项时，只允许新增策略或扩展配置，不允许把所有公式写进一个大类。

### 9.2 平台适配器

必须封装第三方平台调用：

- `CodeforcesAdapter`
- `NowcoderAdapter`

Controller 不得直接调用第三方接口。

### 9.3 同步与导入

必须独立拆分：

- `ImportPreviewService`
- `ImportConfirmService`
- `PlatformSyncJob`
- `PlatformSyncLogService`

## 10. 接口设计

统一响应结构：

```json
{
  "success": true,
  "data": {},
  "message": null,
  "code": "OK",
  "timestamp": "2026-08-29T10:00:00Z"
}
```

统一错误结构：

```json
{
  "success": false,
  "data": null,
  "message": "学生不存在",
  "code": "STUDENT_NOT_FOUND",
  "timestamp": "2026-08-29T10:00:00Z"
}
```

### 10.1 认证

- `POST /api/auth/login`
- `POST /api/auth/refresh`
- `POST /api/auth/logout`
- `GET /api/auth/me`
- `PUT /api/auth/password`

### 10.2 学生

- `GET /api/students`
- `POST /api/students`
- `GET /api/students/:id`
- `PUT /api/students/:id`
- `DELETE /api/students/:id`
- `GET /api/students/:id/platform-profiles`
- `PUT /api/students/:id/platform-profiles`

### 10.3 考核周期

- `GET /api/periods`
- `POST /api/periods`
- `PUT /api/periods/:id`
- `POST /api/periods/:id/close`
- `POST /api/periods/:id/reopen`

### 10.4 考勤

- `GET /api/periods/:periodId/attendance`
- `POST /api/periods/:periodId/attendance`
- `PUT /api/attendance/:id`
- `DELETE /api/attendance/:id`

### 10.5 牛客

- `GET /api/periods/:periodId/contests`
- `POST /api/periods/:periodId/contests`
- `PUT /api/contests/:id`
- `DELETE /api/contests/:id`
- `GET /api/contests/:contestId/scores`
- `POST /api/contests/:contestId/scores`
- `PUT /api/nowcoder-scores/:id`
- `DELETE /api/nowcoder-scores/:id`
- `POST /api/students/:studentId/nowcoder/sync`
- `POST /api/periods/:periodId/nowcoder/sync`

### 10.6 Codeforces

- `GET /api/periods/:periodId/codeforces`
- `POST /api/periods/:periodId/codeforces`
- `PUT /api/codeforces/:id`
- `POST /api/codeforces/:id/sync`
- `POST /api/students/:studentId/codeforces/sync`
- `POST /api/periods/:periodId/codeforces/sync`
- `GET /api/platform-sync/logs`
- `POST /api/platform-sync/:logId/retry`

### 10.7 评分

- `POST /api/periods/:periodId/scores/calculate`
- `GET /api/periods/:periodId/scores`
- `GET /api/periods/:periodId/scores/:studentId`
- `GET /api/periods/:periodId/scores/export`

### 10.8 评分规则

- `GET /api/scoring-rules`
- `POST /api/scoring-rules/draft`
- `PUT /api/scoring-rules/:id`
- `POST /api/scoring-rules/:id/publish`
- `POST /api/scoring-rules/:id/archive`
- `POST /api/scoring-rules/:id/preview`
- `GET /api/scoring-rules/:id/history`

### 10.9 导入导出

- `POST /api/imports/students/preview`
- `POST /api/imports/students/confirm`
- `POST /api/imports/attendance/preview`
- `POST /api/imports/attendance/confirm`
- `POST /api/imports/nowcoder/preview`
- `POST /api/imports/nowcoder/confirm`
- `POST /api/imports/codeforces/preview`
- `POST /api/imports/codeforces/confirm`
- `GET /api/imports/templates/:type`

## 11. 导入与同步流程

### 11.1 导入流程

1. 上传文件
2. 解析文件
3. 返回预览结果和错误行
4. 管理员确认
5. 事务写入数据库

### 11.2 平台同步流程

1. 校验学生平台账号是否存在
2. 调用平台适配器
3. 记录同步日志
4. 落库原始响应
5. 更新业务表
6. 触发重新计算预览或正式计算

同步任务必须异步执行，失败后支持重试和查看错误原因。

## 12. 页面需求

前端采用 Vue 3 + Vite 独立前端，通过 API 与后端交互。

### 12.1 登录页

- 用户名
- 密码
- 错误提示
- 登录状态保持

### 12.2 仪表盘

- 当前考核周期
- 学生总数
- 已录入人数
- 平均总分
- 等级分布
- 最近计算时间

### 12.3 学生管理页

- 分页
- 搜索
- 新增、编辑、停用
- 批量导入
- 导出
- 查看平台绑定信息

### 12.4 考勤页

- 选择考核周期
- 表格录入
- 批量导入
- 校验提示
- 分数预览

### 12.5 牛客页

- 比赛管理
- 排名录入
- 单场成绩查看
- 平均成绩查看
- 导入预览

### 12.6 Codeforces 页

- 手工录入
- 按 Handle 查询
- 同步状态展示
- 最近同步时间
- 难度分布图

### 12.7 评分规则页

- 权重配置
- 缺失数据策略
- 等级区间配置
- 预览结果
- 发布版本管理

### 12.8 个人成绩页

- 仅查看本人数据
- 当前总分
- 当前等级
- 各项分数
- 历史变化趋势

## 13. 测试要求

必须编写以下测试：

- 考勤分计算
- 牛客单场和多场聚合
- Codeforces 数量分和难度分
- 综合分计算
- 等级区间判断
- 缺失数据策略
- 排名排序
- 权重校验
- 导入预览与确认
- 平台同步失败重试
- 权限拦截

推荐至少覆盖：

- Service 单元测试
- Repository 集成测试
- Controller 接口测试
- 关键评分策略测试

## 14. 安全与质量要求

- 密码必须加密存储，使用 BCrypt。
- 认证建议使用 Access Token + Refresh Token。
- 所有输入都必须经过 DTO 校验。
- 所有列表接口必须分页。
- 必须防 SQL 注入和越权访问。
- 导入文件必须限制类型和大小。
- 关键操作必须写审计日志。
- 评分计算必须走数据库事务。
- 数值计算必须用 `BigDecimal`，禁止直接依赖浮点误差。
- Swagger 必须可用。
- 禁止在前端单独实现最终评分逻辑。

## 15. Docker 与环境变量

### 15.1 Docker Compose

- `postgres`
- `redis`
- `app`

### 15.2 环境变量

- `DATABASE_URL`
- `REDIS_URL`
- `JWT_ACCESS_SECRET`
- `JWT_REFRESH_SECRET`
- `JWT_ACCESS_EXPIRES_IN`
- `JWT_REFRESH_EXPIRES_IN`
- `SERVER_PORT`
- `SPRING_PROFILES_ACTIVE`
- `CODEFORCES_API_BASE_URL`
- `NOWCODER_API_BASE_URL`
- `PLATFORM_API_TIMEOUT_MS`
- `PLATFORM_API_RATE_LIMIT`

## 16. AI 生成顺序

AI 生成代码时必须按以下顺序执行，且每一步完成后项目都应可运行：

1. 初始化 Maven 多模块工程和基础目录
2. 建立公共返回体、异常体系、校验器和通用工具
3. 建立数据库模型和迁移脚本
4. 实现认证、用户和权限模块
5. 实现学生与考核周期模块
6. 实现考勤、牛客、Codeforces 模块
7. 实现平台适配器、同步任务和同步日志
8. 实现评分引擎、策略类和规则版本管理
9. 实现导入导出和模板下载
10. 实现后台页面和个人成绩页面
11. 实现统计报表和图表
12. 编写测试
13. 配置 Docker、启动脚本和 README
14. 运行测试并修复问题

每一步都必须输出可直接运行的完整代码，不允许只给伪代码。

## 17. 验收标准

系统完成后必须满足：

- 管理员可以创建考核周期
- 管理员可以配置并发布评分规则
- 管理员可以通过权重、缺失数据策略和等级区间调整评分
- 教练可以导入三类业务数据
- 系统可以正确计算每名学生的三项分数、总分和等级
- Codeforces 分和牛客分会按规则计入总分
- 系统可以生成总分、等级和排名
- 能查看每项分数的计算明细
- 能导出评分结果
- 学生只能查看自己的数据
- 学生档案可保存平台账号，并由管理员触发同步
- 管理员可以手动修改或上传平台数据
- 规则修改不会污染历史结果
- 重复数据和非法数据会被明确拒绝
- 项目可通过 Docker Compose 启动
- 前端、后端、测试和数据库迁移都可以正常运行

如果本文与原始口头需求冲突，以本文为准。
