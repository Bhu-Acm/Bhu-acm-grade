# BHU ACM 综合评分系统

面向 ACM 新生培养的综合评分系统，计划统一管理学生信息、考核周期、考勤、牛客成绩、Codeforces 数据、评分规则和统计结果。

当前项目采用 Java 21、Spring Boot 3.x 和 Maven 多模块结构，按照单体分层架构逐步实现业务模块。

## 当前状态

- 阶段一：项目骨架、基础页面和健康检查已完成。
- 阶段二：统一响应、统一异常、JWT 和 Spring Security 基础链路已加入，认证闭环仍在持续完善。
- 后续阶段：数据库持久化、用户角色权限、学生管理、考核周期和评分模块。

## 技术栈

- Java 21
- Spring Boot 3.3.x
- Spring MVC、Thymeleaf、Spring Security
- Spring Validation、Actuator、Springdoc OpenAPI
- Maven 多模块工程
- JWT（JJWT）
- PostgreSQL、Redis、Flyway（规划中）
- JUnit 5、Spring Boot Test

## 模块结构

```text
acm-grade-common   通用响应、异常、常量和工具类
acm-grade-domain   领域模型和枚举
acm-grade-infra    基础设施配置和持久化能力
acm-grade-web      Web 接口、页面、安全和应用启动入口
```

## 快速开始

### 环境要求

- JDK 21+
- Maven 3.9+，或直接使用项目自带 Maven Wrapper

### 启动应用

Windows：

```powershell
./mvnw.cmd spring-boot:run -pl acm-grade-web
```

通用 Maven：

```bash
mvn spring-boot:run -pl acm-grade-web
```

默认服务地址：`http://localhost:8080`

### 构建与测试

```bash
./mvnw.cmd clean test
```

Windows PowerShell 也可以执行：

```powershell
./mvnw.cmd clean package
```

## 当前接口

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/` | 系统首页 |
| GET | `/api/health/ping` | 自定义健康检查 |
| GET | `/actuator/health` | Spring Boot 健康检查 |
| GET | `/swagger-ui.html` | OpenAPI 文档页面 |
| GET | `/v3/api-docs` | OpenAPI JSON |

## 配置

主要配置位于 `acm-grade-web/src/main/resources/application.yml`，支持通过环境变量覆盖：

| 环境变量 | 说明 | 默认值 |
| --- | --- | --- |
| `SERVER_PORT` | Web 服务端口 | `8080` |
| `SPRING_PROFILES_ACTIVE` | Spring Profile | `dev` |
| `JWT_ACCESS_SECRET` | Access Token 密钥 | 仅用于开发环境的占位值 |
| `JWT_REFRESH_SECRET` | Refresh Token 密钥 | 仅用于开发环境的占位值 |
| `JWT_ACCESS_EXPIRES_IN` | Access Token 有效期（秒） | `3600` |
| `JWT_REFRESH_EXPIRES_IN` | Refresh Token 有效期（秒） | `604800` |
| `CODEFORCES_API_BASE_URL` | Codeforces API 地址 | 官方 API 地址 |
| `NOWCODER_API_BASE_URL` | 牛客 API 地址 | 默认配置地址 |

生产环境必须使用独立且足够长度的 JWT 密钥，不要使用配置文件中的默认占位值。

## 开发约定

- Controller 只负责请求接收、校验、权限判断和调用应用服务。
- 业务规则放在领域服务或应用服务中，不直接写在页面控制器里。
- 所有 API 使用统一成功响应和统一错误响应结构。
- 密码只允许以 BCrypt 哈希形式存储。
- 时间统一使用 UTC 保存，页面按 `Asia/Shanghai` 展示。
- 评分、金额、权重和比例计算使用 `BigDecimal`。
- 所有关键业务变更应保留可追踪的审计信息。

## 规划中的核心接口

```text
POST /api/auth/login
POST /api/auth/refresh
POST /api/auth/logout
GET  /api/auth/me

学生管理、考核周期、考勤、牛客、Codeforces、评分、导入导出和报表接口将按阶段逐步实现。
```

## 许可证

当前项目用于 BHU ACM 内部开发和学习，许可证策略以后续仓库约定为准。
