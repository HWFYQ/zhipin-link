# 栖职招聘 JobHuntHub

一个基于 **Vue 3 + Spring Boot 3 + Spring AI** 的招聘求职平台，覆盖求职者、招聘者、管理员三类角色的完整业务闭环，并接入大模型能力辅助简历优化、职位推荐与招聘决策。

## 功能特性

**求职者**

- 职位搜索、职位详情、收藏职位
- 简历在线编辑与管理，支持 AI 简历优化、自我评价生成、职位匹配度分析
- 在线投递、撤回投递、投递进度跟踪
- 面试邀约查看与确认、站内消息沟通
- 个人数据看板与投递统计

**招聘者**

- 企业信息维护与认证
- 职位发布、编辑、上下架管理
- 收到投递的处理与状态流转、面试邀请管理
- AI 候选人推荐、面试问题生成、职位描述优化、薪资与竞争力分析
- 招聘数据统计看板

**管理员**

- 用户管理（增删改查、角色调整、密码重置、状态管理）
- 企业认证审核、职位审核
- 投递 / 面试 / 职位数据统计与可视化
- 角色权限与系统设置

## 技术栈

| 层次 | 技术 |
| --- | --- |
| 前端 | Vue 3.5、Vite 7、Element Plus 2.11、Pinia 3、Vue Router 4、Axios、ECharts 6、wangEditor |
| 后端 | Java 21、Spring Boot 3.4、Spring Security + JWT、MyBatis-Plus 3.5、WebSocket |
| 数据存储 | MySQL 8.0、Redis |
| AI 能力 | Spring AI 1.0（OpenAI 兼容协议），默认对接 SiliconFlow（DeepSeek-V3），支持 AI 对话流式输出 |
| 接口文档 | Knife4j（OpenAPI 3） |

## 项目结构

```
job-hunt-hub/
├── JobHuntHub-Frontend/            # 前端工程
│   ├── src/
│   │   ├── api/                    # 接口请求封装
│   │   ├── components/             # 公共组件
│   │   ├── layouts/                # 前台 / 后台布局
│   │   ├── router/                 # 路由与登录、角色守卫
│   │   ├── stores/                 # Pinia 状态管理
│   │   └── views/                  # 页面：jobseeker / recruiter / admin
│   ├── .env                        # 前端环境变量（仅公开配置）
│   └── vite.config.js              # 开发代理：/api、/uploads → 后端
├── JobHuntHubSpringAI-backend/     # 后端工程
│   └── src/main/java/com/echoofmemories/project/
│       ├── controller/             # REST 接口
│       ├── service/                # 业务逻辑
│       ├── mapper/                 # MyBatis-Plus 数据访问
│       ├── entity/ dto/            # 实体与传输对象
│       ├── config/                 # AI、Redis、WebSocket、Swagger 等配置
│       ├── security/               # JWT 过滤器与权限注解
│       └── utils/                  # 工具类
└── sql/job_hunt_hub.sql            # 数据库结构 + 演示数据
```

## 快速开始

### 环境要求

- JDK 21
- Maven 3.8+
- Node.js 20.19+ 或 22.12+
- MySQL 8.0+
- Redis 6.0+

### 1. 初始化数据库

```sql
CREATE DATABASE job_hunt_hub DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
```

```bash
mysql -u root -p job_hunt_hub < sql/job_hunt_hub.sql
```

脚本包含表结构和一批演示数据（用户、企业、职位、投递、面试等）。

### 2. 启动后端

在 `JobHuntHubSpringAI-backend` 目录执行：

```bash
mvn spring-boot:run
```

启动前请确认 MySQL、Redis 已运行，并按需通过环境变量覆盖配置（见下表）。IDEA 用户也可在 Run Configuration → Environment variables 中填写。

### 3. 启动前端

```bash
cd JobHuntHub-Frontend
npm install
npm run dev
```

### 4. 访问

> 以下为本地开发地址，仅在本机运行服务后可访问，其他人无法打开。

| 本地地址 | 说明 |
| --- | --- |
| `http://localhost:5173` | 前端页面 |
| `http://localhost:8006/api` | 后端接口根路径 |
| `http://localhost:8006/api/doc.html` | Knife4j 接口文档 |

如需让他人在线访问，请参考下方「部署上线（免费方案）」，部署完成后把公网地址补充到这里。

### 演示账号

初始化脚本中的数据密码统一为 `123456`：

| 账号 | 角色 |
| --- | --- |
| `admin` | 管理员 |
| `zhangsan_dev` | 求职者 |
| `hr_zhang_feixun` | 招聘者 |

## 环境变量

后端 `application.yml` 中的敏感项已全部改为环境变量占位符，未设置时使用本地开发默认值。

| 变量 | 说明 | 默认值 |
| --- | --- | --- |
| `SERVER_PORT` | 后端端口 | `8006` |
| `DB_URL` | MySQL 连接串 | `jdbc:mysql://127.0.0.1:3306/job_hunt_hub?...` |
| `DB_USERNAME` | 数据库用户名 | `root` |
| `DB_PASSWORD` | 数据库密码 | `123456` |
| `REDIS_HOST` | Redis 地址 | `127.0.0.1` |
| `REDIS_PORT` | Redis 端口 | `6379` |
| `REDIS_PASSWORD` | Redis 密码 | `123456` |
| `REDIS_SSL` | Redis 是否启用 TLS（云 Redis 通常需要） | `false` |
| `JWT_SECRET` | JWT 签名密钥，生产环境必须修改 | `dev-only-secret-change-me-in-production` |
| `UPLOAD_PATH` | 文件上传目录 | `${user.dir}/uploads/` |
| `SILICONFLOW_API_KEY` | AI 服务密钥，未配置时 AI 功能不可用 | `sk-no-key-configured` |
| `AI_BASE_URL` | AI 服务地址（OpenAI 兼容） | `https://api.siliconflow.cn` |

PowerShell 示例：

```powershell
$env:DB_PASSWORD="your_password"
$env:JWT_SECRET="your-random-secret"
$env:SILICONFLOW_API_KEY="sk-xxxxxxxx"
mvn spring-boot:run
```

> `SILICONFLOW_API_KEY` 仅用于本地调试，请勿提交到仓库。未配置密钥时服务仍可正常启动，但简历优化、AI 对话等接口会调用失败。

## 部署上线（免费方案）

推荐组合：**前端 Vercel + 后端 Render + MySQL（TiDB Cloud Serverless）+ Redis（Upstash）**，均有免费额度。仓库中已准备好后端 `Dockerfile` 与前端 `vercel.json`。

### 1. 准备云数据库

1. 注册 TiDB Cloud，创建 Serverless 集群，记录 host、port（默认 `4000`）、用户名、密码。
2. 新建数据库 `job_hunt_hub` 并导入 `sql/job_hunt_hub.sql`：

```bash
mysql -h <host> -P 4000 -u <user> -p --ssl-mode=REQUIRED job_hunt_hub < sql/job_hunt_hub.sql
```

3. 后端使用的连接串：

```text
jdbc:mysql://<host>:4000/job_hunt_hub?useUnicode=true&characterEncoding=utf-8&useSSL=true&serverTimezone=GMT%2b8&allowPublicKeyRetrieval=true
```

### 2. 准备云 Redis

在 Upstash 创建免费 Redis，记录 host、port、password，并设置 `REDIS_SSL=true`（云 Redis 通常要求 TLS）。若使用不支持 TLS 的实例则保持 `false`。

### 3. 部署后端（Render）

1. 将项目推送到 GitHub。
2. Render → New → Web Service，选择该仓库，Root Directory 填 `JobHuntHubSpringAI-backend`，Runtime 选 **Docker**。
3. 在 Environment 中配置：`DB_URL`、`DB_USERNAME`、`DB_PASSWORD`、`REDIS_HOST`、`REDIS_PORT`、`REDIS_PASSWORD`、`REDIS_SSL=true`、`JWT_SECRET`、`SILICONFLOW_API_KEY`。
4. 部署完成后访问 `https://<服务名>.onrender.com/api/doc.html` 验证接口是否正常。

### 4. 部署前端（Vercel）

1. Vercel → Add New → Project，导入同一仓库，Root Directory 选 `JobHuntHub-Frontend`，框架自动识别为 Vite。
2. 配置环境变量 `VITE_API_BASE_URL=https://<服务名>.onrender.com/api`（必须保留 `/api` 前缀，结尾不要带 `/`）。
3. Deploy，之后每次 push 会自动重新构建。

### 上线后的已知限制

- 免费后端实例空闲会休眠，首次访问需要 30～60 秒冷启动；演示前先访问一次 `/api/doc.html` 预热。
- 容器文件系统是临时的，上传的头像与附件在重启后丢失，需要持久化可接入对象存储（如 Cloudflare R2）。
- 演示数据中的头像已使用公网地址；若线上仍上传文件，其访问地址会指向临时容器，重启后失效。
- 免费实例内存有限（如 Render 为 512MB），若 JVM 启动失败，可改用 Hugging Face Spaces 的 Docker 方式部署。

## 说明

本项目仅用于学习与交流，初始化脚本中的用户、企业、职位等信息均为演示数据。
