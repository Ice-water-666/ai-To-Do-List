# SmartTodo 智能待办事项管理系统

> 一个支持完整业务流程流转、角色权限控制、并集成 AI 辅助能力的待办事项管理平台。
> 软件生产实习结课项目（2025-2026 学年第二学期）

## 项目简介

用户在创建待办后，可经历 **草稿 → 待分配 → 进行中 → 已完成 → 已归档** 的完整状态流转。
系统同时提供 AI 智能分类与优先级建议功能，帮助用户更高效地管理任务。

## 技术栈

| 层级    | 技术                                                                  |
|-------|---------------------------------------------------------------------|
| 前端    | Vue 3 + Vue Router + Pinia + TypeScript + Element Plus + Axios + Vite |
| 后端    | Spring Boot 3.2 + MyBatis-Plus + Spring Security + JWT                |
| 数据库  | SQLite 3（嵌入式，开箱即用）|
| 构建    | Maven / Vite                                                          |
| 版本控制 | Git                                                                |

## 目录结构

```
smarttodo/
├── backend/                # Spring Boot 后端
│   ├── pom.xml
│   ├── data/                 # SQLite 数据库文件目录（首次启动自动生成）
│   └── src/main/
│       ├── java/com/sx/smarttodo/
│       │   ├── SmartTodoApplication.java
│       │   ├── ai/             # AI 智能推荐（接口 + 本地实现）
│       │   ├── common/         # 通用返回、异常、枚举、工具
│       │   ├── config/         # Security / MyBatis-Plus 配置
│       │   ├── controller/     # Auth / Todo / Category / Admin
│       │   ├── dto/            # 请求 DTO
│       │   ├── entity/         # 实体类
│       │   ├── mapper/         # MyBatis-Plus Mapper
│       │   ├── security/       # JWT 工具与过滤器
│       │   ├── service/        # 业务接口与实现
│       │   └── vo/             # 视图对象
│       └── resources/
│           ├── application.yml
│           └── db/schema-sqlite.sql   # SQLite 表结构与初始数据（启动时自动执行）
└── frontend/               # Vue 3 前端
    ├── package.json
    ├── vite.config.ts
    ├── index.html
    └── src/
        ├── api/            # axios API 封装
        ├── assets/         # 样式
        ├── layouts/        # 主布局
        ├── router/         # 路由
        ├── stores/         # Pinia
        ├── types/          # 类型定义与常量
        ├── utils/          # axios 封装
        └── views/          # 页面：auth / todo / admin
```

## 环境要求

- JDK 17+
- Node.js 18+
- Maven 3.8+
- Git
- 无需安装数据库（已内嵌 SQLite）

## 快速开始

### 1. 启动后端

```bash
cd backend
mvn clean install
mvn spring-boot:run
```

> 首次启动时，应用会自动在 `backend/data/smarttodo.db` 创建 SQLite 数据库文件，并初始化表结构与示例数据。**无需任何手动建库操作**。
>
> 默认账号：
> - 管理员：`admin` / `123456`
> - 普通用户：`demo` / `123456`

后端将运行在 **http://localhost:8080**

### 2. 启动前端

```bash
cd frontend
npm install
npm run dev
```

前端将运行在 **http://localhost:5173**

### 3. 访问系统

打开浏览器访问 http://localhost:5173，使用上述账号登录。

> 如需重置数据，删除 `backend/data/smarttodo.db` 后重新启动后端即可。

## 核心功能

### 1. 用户模块
- 用户注册（密码 BCrypt 加密存储）
- 用户登录（JWT Token 鉴权）
- 用户登出（前端清除 Token）
- 角色区分：普通用户（USER）/ 管理员（ADMIN）

### 2. 待办事项完整业务流程
```
DRAFT（草稿）→ PENDING（待分配）→ IN_PROGRESS（进行中）→ COMPLETED（已完成）→ ARCHIVED（已归档）
```

业务规则：
- 草稿状态可自由编辑；提交后不可再编辑
- 只有创建者或管理员可以修改待办内容
- 进行中的待办不能直接删除，必须先完成或取消
- 已完成的任务不可再次编辑，只能归档或删除
- 管理员可查看和管理所有用户的待办事项

### 3. AI 增强功能
- **智能分类**：根据标题和描述自动推荐分类标签（工作/学习/生活/健康/财务）
- **智能优先级建议**：根据关键词推荐优先级（高/中/低）
- **智能摘要**：长描述自动生成简短摘要

> 默认实现为基于关键词的本地算法（`LocalAiService`），可替换为对接通义千问/OpenAI 等大模型。

### 4. 管理员控制台
- 数据看板：状态分布统计
- 全部待办：跨用户查看与筛选
- 用户管理：查看所有用户

## RESTful API 一览

| 方法   | 路径                          | 功能           | 权限       |
|------|-----------------------------|--------------|----------|
| POST | /api/auth/register          | 用户注册         | 公开       |
| POST | /api/auth/login             | 用户登录         | 公开       |
| POST | /api/auth/logout            | 用户登出         | 已登录      |
| GET  | /api/auth/me                | 获取当前用户       | 已登录      |
| GET  | /api/categories             | 分类列表         | 已登录      |
| GET  | /api/todos                  | 待办列表（支持筛选）  | 已登录      |
| POST | /api/todos                  | 创建待办（草稿）    | 已登录      |
| GET  | /api/todos/{id}             | 待办详情         | 创建者/管理员 |
| PUT  | /api/todos/{id}             | 更新待办         | 创建者/管理员 |
| DELETE | /api/todos/{id}           | 删除待办         | 创建者/管理员 |
| PUT  | /api/todos/{id}/status      | 状态流转         | 创建者/管理员 |
| POST | /api/todos/{id}/submit      | 提交草稿→待分配    | 创建者      |
| POST | /api/todos/{id}/start       | 开始处理→进行中    | 创建者      |
| POST | /api/todos/{id}/complete    | 标记完成         | 创建者      |
| POST | /api/todos/{id}/archive     | 归档           | 创建者/管理员 |
| GET  | /api/todos/ai/suggest       | AI 智能推荐      | 已登录      |
| GET  | /api/admin/users            | 全部用户         | 管理员      |
| GET  | /api/admin/todos            | 全部待办         | 管理员      |
| GET  | /api/admin/stats            | 系统统计         | 管理员      |

## Git 部署

```bash
# 在项目根目录
git init
git add .
git commit -m "feat: 项目初始化 - 后端 Spring Boot + 前端 Vue 3 + AI 推荐"
git remote add origin https://github.com/yourusername/smarttodo.git
git push -u origin main
```

## 系统截图

主要界面（占位）：
- 登录页：`/login`
- 待办列表：`/todo/list`
- 新建/编辑待办：`/todo/edit`
- 管理员数据看板：`/admin/dashboard`

## 测试用例（黑盒）

| 编号  | 场景    | 输入          | 预期            |
|-----|-------|-------------|---------------|
| TC-001 | 注册成功 | 合法用户信息 | 注册成功，自动登录 |
| TC-002 | 注册失败-用户名重复 | 已存在用户名 | 提示「用户名已存在」 |
| TC-003 | 登录成功 | 正确用户名/密码 | 返回 Token，跳转主页 |
| TC-004 | 登录失败 | 错误密码      | 提示「用户名或密码错误」 |
| TC-005 | 创建待办 | 标题+描述    | 状态 DRAFT       |
| TC-006 | 提交待办 | DRAFT 待办   | 状态 PENDING     |
| TC-007 | 开始处理 | PENDING 待办 | 状态 IN_PROGRESS |
| TC-008 | 标记完成 | IN_PROGRESS | 状态 COMPLETED   |
| TC-009 | 归档    | COMPLETED   | 状态 ARCHIVED    |
| TC-010 | 非法状态流转 | DRAFT→COMPLETED | 返回 400     |
| TC-011 | 非创建者修改 | 他人待办     | 返回 403         |
| TC-012 | 管理员查看所有 | 管理员 Token | 返回所有用户待办   |
| TC-013 | AI 智能分类 | 标题+描述    | 返回推荐标签       |
| TC-014 | 删除进行中 | IN_PROGRESS | 报错「不能直接删除」 |

## AI 工具使用说明

实际开发过程中使用了如下 AI Coding 工具：

- **通义灵码（阿里云）**：用于生成 Spring Boot Controller 模板、MyBatis-Plus Mapper、Axios API 封装、状态流转业务逻辑等。
- **Cursor**：用于 JWT 拦截器、Vue 3 组合式 API 组件、AI 分类接口调试等。

AI 在本项目中的代码生成占比约 **60%**，开发者主要负责：
- 业务规则定义与状态机设计
- 代码 Review 与重构
- Bug 修复与最终调试

## License

仅用于课程学习。
