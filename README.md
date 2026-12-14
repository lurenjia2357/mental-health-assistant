# 心理健康 AI 助手

一个前后端分离的心理健康辅助平台。用户可以使用 AI 咨询、记录情绪日记和浏览心理知识文章；管理员可以维护知识文章、查看咨询与日记记录，并通过数据看板查看平台统计。

> 本项目用于学习和技术实践，AI 输出仅供参考，不构成医疗诊断或治疗建议。

## 功能

### 用户端

- 用户注册、登录及个人身份令牌管理。
- AI 咨询：创建会话、分页查看会话列表、读取历史消息、删除会话；模型回复通过 SSE 流式返回。
- 会话情绪分析：根据咨询会话生成情绪分析结果。
- 情绪日记：提交情绪评分、触发因素和感想，并生成结构化 AI 分析。
- 心理知识库：按分类浏览文章，支持搜索、分页及文章详情。

### 管理端

- 数据看板：查看平台概览、情绪趋势、咨询统计和用户活跃度。
- 知识文章：文章增删改查、发布状态管理、富文本编辑和封面上传。
- 咨询记录：查询会话及消息详情。
- 情绪日记：分页筛选和查看日记及其分析结果，支持删除记录。

## 技术栈

| 范围 | 技术 |
|---|---|
| 前端 | Vue 3、TypeScript、Vite、Vue Router、Pinia、Element Plus、Axios |
| 可视化与编辑 | ECharts、Tiptap |
| 流式对话 | Spring AI、SSE、`@microsoft/fetch-event-source` |
| 后端 | Java 25、Spring Boot 4、Spring Security、Spring Validation |
| 数据库访问 | MyBatis-Plus、MySQL |
| 认证与辅助 | JWT（java-jwt）、BCrypt、Hutool |

## 项目结构

```text
.
├── mental_health_assistant/
│   └── src/
│       ├── api/                 # 登录、咨询、日记、知识库、统计等接口调用
│       ├── layouts/             # 用户端和管理端布局
│       ├── router/              # 页面路由和导航守卫
│       ├── stores/              # Pinia 用户状态
│       ├── utils/               # Axios 实例和请求/响应拦截器
│       └── views/               # 页面
└── mental_health_assistant_server/
    └── src/main/
        ├── java/org/example/mental_health_assistant_server/
        │   ├── common/          # 统一响应、状态码、全局异常处理
        │   ├── config/          # Spring Security、AI 等配置
        │   ├── controller/      # REST 与 SSE 接口
        │   ├── convert/         # DTO 与实体转换
        │   ├── DTO/             # 请求和响应对象
        │   ├── entity/          # 数据库实体
        │   ├── enums/           # 用户类型、消息类型等枚举
        │   ├── exception/       # 业务异常
        │   ├── mapper/          # MyBatis-Plus 数据访问
        │   ├── service/          # 业务逻辑及 AI 服务
        │   └── util/             # JWT 工具和认证过滤器
        └── resources/
            ├── application.example.yaml
            └── application.yaml  # 本地创建，不提交
```

## 环境要求

- JDK 25
- Node.js 20 或更高版本
- MySQL 8.0 或更高版本
- DeepSeek API Key（调用 AI 功能时需要）

## 本地运行

### 1. 创建数据库

```sql
CREATE DATABASE mental_health_assistant_server_database
DEFAULT CHARACTER SET utf8mb4;
```

当前仓库未提供数据库建表 SQL，也没有自动初始化表结构的配置。运行前需要先在该数据库中创建项目所需的数据表；仅创建空数据库还不能直接使用各项功能。

### 2. 配置后端

复制 `mental_health_assistant_server/src/main/resources/application.example.yaml` 为同目录下的 `application.yaml`，填写本地数据库账号密码、DeepSeek API Key 和 JWT 密钥。模板中的主要配置如下：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/mental_health_assistant_server_database
    username: your_database_username
    password: your_database_password
  ai:
    openai:
      api-key: your_deepseek_api_key
      base-url: https://api.deepseek.com
      chat:
        model: deepseek-flash

jwt:
  secret: your_jwt_secret_at_least_32_characters

server:
  port: 10086
```

保留示例文件中的其他 JDBC 参数、MyBatis-Plus 设置和文件上传目录。不要提交包含真实凭据的 `application.yaml`。

启动后端（Windows PowerShell）：

```powershell
cd mental_health_assistant_server
.\mvnw.cmd spring-boot:run
```

macOS / Linux：

```bash
cd mental_health_assistant_server
./mvnw spring-boot:run
```

后端默认监听 `http://localhost:10086`。

### 3. 启动前端

另开一个终端：

```bash
cd mental_health_assistant
npm install
npm run dev
```

Vite 开发服务器会将 `/api` 请求代理到 `http://localhost:10086`。

构建前端：

```bash
npm run build
```

## 页面路由

| 路径 | 页面 |
|---|---|
| `/auth/login` | 登录 |
| `/auth/register` | 注册 |
| `/home` | 用户首页 |
| `/consultation` | AI 咨询 |
| `/emotion-diary` | 用户情绪日记（需登录） |
| `/knowledge` | 心理知识库 |
| `/knowledge/article/:id` | 文章详情 |
| `/admin/dashboard` | 管理端数据看板 |
| `/admin/knowledge` | 知识文章管理 |
| `/admin/sessions` | 咨询记录 |
| `/admin/emotion-diary` | 管理端情绪日记 |

前端路由守卫会限制未登录用户进入登录保护页面，并限制普通用户进入 `/admin` 页面。后端也通过 JWT 过滤器和接口中的用户类型校验保护相关接口；前端路由限制本身不代替后端鉴权。

## 主要 API

| 路径 | 说明 |
|---|---|
| `/api/user/login`、`/api/user/register` | 登录与注册 |
| `/api/psychological-chat/session/start` | 创建咨询会话 |
| `/api/psychological-chat/stream` | SSE 流式发送咨询消息 |
| `/api/psychological-chat/sessions` | 查询会话列表 |
| `/api/psychological-chat/sessions/{sessionId}/messages` | 查询会话消息 |
| `/api/psychological-chat/sessions/{sessionId}` | 删除会话 |
| `/api/psychological-chat/sessions/{sessionId}/emotion` | 分析会话情绪 |
| `/api/emotion-diary/submit` | 提交情绪日记 |
| `/api/emotion-diary/admin/page` | 管理端分页查询日记 |
| `/api/knowledge/category/list` | 查询知识分类 |
| `/api/knowledge/article/page` | 分页查询文章 |
| `/api/knowledge/article/{id}` | 查询文章详情 |
| `/api/knowledge/article`、`/api/knowledge/article/{id}` | 创建、更新文章（管理员） |
| `/api/knowledge/article/{id}/status` | 修改文章状态（管理员） |
| `/api/data-analytics/overview` | 查询管理端统计数据 |
| `/api/file/upload` | 上传文章封面（管理员） |

除登录、注册及公开知识文章查询外，接口按实现要求携带 `Authorization: Bearer <token>`；管理员功能还会校验用户类型。具体请求参数和响应字段以对应 DTO 与 Controller 实现为准。

## 实现说明

- 后端使用 `ReturnResult` 统一封装业务响应，并通过 `@RestControllerAdvice` 集中处理参数校验异常、业务异常和兜底异常。
- JWT 过滤器验证请求令牌；登录密码由 BCrypt 编码后存储。
- AI 咨询使用 Spring AI 接入 OpenAI 兼容接口（配置指向 DeepSeek），通过 SSE 发送回复片段及结束事件。
- 前端 Axios 请求拦截器在存在令牌时添加 `Authorization` 请求头；响应拦截器处理统一响应体并返回业务数据。
- ECharts 展示后端统计结果；Tiptap 用于管理端文章富文本编辑。

## 配置与安全

- 不要将数据库密码、API Key、JWT 密钥等真实凭据提交到版本控制。
- 本地 `application.yaml` 应仅保存开发环境配置；部署时请使用安全的密钥管理方式。
- 上传目录由 `file.upload-dir` 配置，部署环境需保证应用对目标目录有写入权限。
- 项目是学习实践项目，正式部署前应根据实际业务补充隐私保护、日志脱敏、备份、限流和生产环境安全配置。