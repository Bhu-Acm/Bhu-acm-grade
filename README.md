# ACM 综合评分系统

Java 21 + Spring Boot 3 后端，Vue 3 + Vite 前端。

## 架构
- `acm-grade-common`：公共返回、异常、工具
- `acm-grade-domain`：领域枚举
- `acm-grade-infra`：实体、仓储、配置、初始化
- `acm-grade-web`：REST API、认证、同步、评分、导入、报表
- `acm-grade-frontend`：独立 Vue 前端

## 权限
- `SUPER_ADMIN`：全量管理
- `COACH`：学生、考勤、同步、导入、报表、评分预览
- `STUDENT`：查看个人评分与报表

## 启动
先复制环境文件：
```bash
cp .env.example .env
```

本地后端：
```powershell
.\mvnw.cmd spring-boot:run -pl acm-grade-web
```

本地前端：
```bash
cd acm-grade-frontend
npm install
npm run dev
```

Docker：
```bash
docker compose up --build
```

也可以直接运行 `scripts/start.ps1` 或 `scripts/start.sh`。

## 默认账号
- `admin / Admin@12345`
- `coach / Coach@12345`
- `student / Student@12345`

## 配置
复制 `.env.example` 后按需修改。

## 主要规则
- 评分与报表计算全部在后端
- 所有分数使用 `BigDecimal`
- 平台同步走适配器层，不直接在 Controller 调第三方
- 人工覆盖不会被静默覆盖
- 导入先预览，再确认

## 主要接口
- 登录：`/api/auth/login`
- 学生：`/api/students`
- 考勤：`/api/periods/:periodId/attendance`
- 牛客：`/api/periods/:periodId/contests`
- Codeforces：`/api/periods/:periodId/codeforces`
- 评分：`/api/periods/:periodId/scores`
- 规则：`/api/scoring-rules`
- 导入：`/api/imports/:type/preview`
- 报表：`/api/reports/*`

## 验证
```powershell
.\mvnw.cmd test -q
cd acm-grade-frontend
npm run build
```

## 常见问题
- 401：重新登录，前端会清理本地登录态
- 导入失败：先下载模板，表头必须一致
- 同步无数据：确认学生平台账号已绑定
