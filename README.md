# 心理健康 AI 助手

基于 Spring Boot 4 + Vue 3 的心理健康辅助平台。用户端提供 AI 心理咨询、情绪日记与心理知识库，管理端提供数据看板、咨询记录、情绪日记与知识文章管理。

## 功能

### 用户端

| 页面 | 路径 | 说明 |
|---|---|---|
| 首页 | `/home` | 平台介绍与入口 |
| AI 咨询 | `/consultation` | SSE 流式对话，多轮上下文，情绪花园分析 |
| 情绪日记 | `/emotion-diary` | 书写日记，AI 结构化情绪分析 |
| 知识库 | `/knowledge` | 文章列表、分类筛选、搜索、分页 |
| 文章详情 | `/knowledge/article/:id` | 富文本渲染 |

### 管理端

| 页面 | 路径 | 说明 |
|---|---|---|
| 数据面板 | `/admin/dashboard` | 概览指标卡 + 情绪趋势 + 咨询统计 + 用户活跃度 |
| 知识文章 | `/admin/knowledge` | 文章增删改查、发布下线、富文本编辑 |
| 咨询记录 | `/admin/sessions` | 会话列表与消息详情 |
| 情绪日记 | `/admin/emotion-diary` | 日记分页查询与 AI 分析详情 |

### 认证

| 页面 | 路径 |
|---|---|
| 登录 | `/auth/login` |
| 注册 | `/auth/register` |

## 技术栈

### 前端

| 依赖 | 版本 |
|---|---|
| Vue | 3.5 |
| TypeScript | 6.0 |
| Vite | 8.3 |
| Vue Router | 5.4 |
| Pinia | 4.1 |
| Element Plus | 2.14 |
| ECharts | 6.1 |
| Axios | 1.20 |
| Tiptap | 3.35 |
| @microsoft/fetch-event-source | 2.0 |

### 后端

| 依赖 | 版本 |
|---|---|
| Java | 25 |
| Spring Boot | 4.1.1 |
| MyBatis-Plus | 3.5.17 |
| MySQL Connector | 随 Spring Boot 管理 |
| Spring Security | 随 Spring Boot 管理 |
| java-jwt | 4.6.2 |
| Spring AI (OpenAI Starter) | 2.0.2 |
| Hutool | 全量工具集 |

## 目录结构

```text
.
├── mental_health_assistant/          前端项目
│   ├── src/
│   │   ├── api/                      接口层，按领域拆分
│   │   ├── assets/                   图片资源
│   │   ├── layouts/                  用户端布局与管理端布局
│   │   ├── router/                   路由与守卫
│   │   ├── stores/                   Pinia 状态
│   │   ├── utils/                    Axios 实例与拦截器
│   │   └── views/                    页面组件
│   └── package.json
│
└── mental_health_assistant_server/   后端项目
    ├── src/main/java/org/example/mental_health_assistant_server/
    │   ├── common/                   统一响应 ReturnResult
    │   ├── config/                   Security、MyBatis-Plus、ChatClient 配置
    │   ├── controller/               接口层
    │   ├── convert/                  实体与 DTO 转换
    │   ├── DTO/                      command 与 response
    │   ├── entity/                   数据库实体
    │   ├── enums/                    UserType、SenderType、MessageType 等
    │   ├── exception/                业务异常与全局异常处理
    │   ├── mapper/                   MyBatis-Plus Mapper
    │   ├── service/                  业务层，含 service/ai 子包
    │   └── util/                     JWT 工具
    ├── src/main/resources/
    │   ├── application.yaml          本地配置（不纳入版本控制）
    │   └── application.example.yaml  配置模板
    └── pom.xml
```

## 快速开始

### 环境要求

- JDK 25
- Node.js 20 及以上
- MySQL 8.0 及以上

### 后端

**1. 创建数据库**

```sql
CREATE DATABASE mental_health_assistant_server_database
    DEFAULT CHARACTER SET utf8mb4;
```

**2. 创建本地配置**

进入 `mental_health_assistant_server/src/main/resources/`，复制模板：

```bash
cp application.example.yaml application.yaml
```

**3. 填写配置**

打开新生成的 `application.yaml`，按下表填写：

| 配置项 | 说明 |
|---|---|
| `spring.datasource.url` | MySQL 连接地址，默认指向 `localhost:3306` |
| `spring.datasource.username` | 数据库账号 |
| `spring.datasource.password` | 数据库密码 |
| `spring.ai.openai.api-key` | DeepSeek API Key |
| `spring.ai.openai.chat.model` | 模型名，默认 `deepseek-flash` |
| `jwt.secret` | JWT 签名密钥，至少 32 字符，自行生成 |

**4. 启动**

```bash
cd mental_health_assistant_server
./mvnw spring-boot:run
```

Windows 环境下用：

```powershell
.\mvnw.cmd spring-boot:run
```

后端默认监听 `10086` 端口。

### 前端

**1. 安装依赖**

```bash
cd mental_health_assistant
npm install
```

**2. 启动开发服务器**

```bash
npm run dev
```

**3. 生产构建**

```bash
npm run build
```

前端通过 Vite 代理转发 `/api` 到后端 `http://localhost:10086`，无需额外配置跨域。

## 接口概览

| Controller | 基础路径 | 功能 |
|---|---|---|
| `UserController` | `/api/user` | 登录、注册、用户信息 |
| `ConsultationChatController` | `/api/psychological-chat` | 会话创建、SSE 流式对话、历史消息、删除会话 |
| `SessionEmotionController` | `/api/psychological-chat/sessions` | 会话情绪分析 |
| `EmotionDiaryController` | `/api/emotion-diary` | 日记提交、管理端分页与删除 |
| `KnowledgeController` | `/api/knowledge` | 分类树、文章分页、详情、增删改查、发布下线 |
| `DataAnalyticsController` | `/api/data-analytics` | 数据看板聚合统计（仅管理员） |
| `UploadFileController` | `/api/file` | 封面上传（仅管理员） |

## 安全说明

- 用户密码使用 BCrypt 加盐哈希存储，数据库中不保存明文
- 接口鉴权基于 JWT，令牌放在 `Authorization: Bearer <token>` 请求头
- 管理端接口统一校验 `UserType.ADMIN`
- 真实配置文件 `application.yaml` 不纳入版本控制，仓库内只提供模板 `application.example.yaml`

## 许可

本项目仅用于学习与技术实践，不构成任何医疗建议或诊断依据。
