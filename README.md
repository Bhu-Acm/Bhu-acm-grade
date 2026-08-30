# ACM 综合评分系统

后端：Java 21 + Spring Boot 3 + Maven 多模块  
前端：Vue 3 + Vite，独立部署

## 当前进度

- 用户、角色、权限模块已完成
- 学生、考核周期、考勤模块已完成
- 后端已切换为纯 REST API
- Thymeleaf 首页已移除
- Vue 前端骨架已创建在 `acm-grade-frontend/`

## 启动

后端：

```powershell
.\mvnw.cmd spring-boot:run -pl acm-grade-web
```

前端：

```bash
cd acm-grade-frontend
npm install
npm run dev
```

默认前端代理到 `http://localhost:8080`

## 目录

- `acm-grade-common` 公共响应、异常、工具
- `acm-grade-domain` 领域枚举
- `acm-grade-infra` 持久化与配置
- `acm-grade-web` Java 后端 API
- `acm-grade-frontend` Vue 前端
