# 智聘Link

**AI 驱动的智能招聘平台，让招聘更高效，让求职更简单。**

![Vue](https://img.shields.io/badge/Vue-3.5-42b883?logo=vuedotjs&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.4-6db33f?logo=springboot&logoColor=white)
![Spring AI](https://img.shields.io/badge/Spring_AI-1.0-6db33f)
![Java](https://img.shields.io/badge/Java-21-ed8b00?logo=openjdk&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-8.0-4479a1?logo=mysql&logoColor=white)
![Redis](https://img.shields.io/badge/Redis-6.0-dc382d?logo=redis&logoColor=white)
![License](https://img.shields.io/badge/演示项目-学习交流-blue)

## 项目简介

> 智聘Link 是一个覆盖 **求职者、招聘者、管理员** 三类角色的招聘求职平台，采用前后端分离架构，基于 Vue 3 + Spring Boot 3 + Spring AI 构建，打通职位发布、简历投递、面试邀约、消息沟通等完整业务闭环。

平台在传统招聘业务之上接入大模型能力（Spring AI），为求职者提供简历优化、自我评价生成、职位匹配度分析等辅助，为招聘者提供候选人推荐、面试问题生成、职位描述优化与薪资竞争力分析，帮助双方更高效地完成匹配。

> 本仓库为项目的**展示主页**；完整源代码已在 [zhipin-link-source](https://github.com/HWFYQ/zhipin-link-source) 开源，欢迎 Star 与交流。

## 功能

**求职者**

- 职位搜索、职位详情、收藏职位
- 简历在线编辑与管理，支持 **AI 简历优化、自我评价生成、职位匹配度分析**
- 在线投递、撤回投递、投递进度跟踪
- 面试邀约查看与确认、站内消息沟通
- 个人数据看板与投递统计

**招聘者**

- 企业信息维护与认证
- 职位发布、编辑、上下架管理
- 收到投递的处理与状态流转、面试邀请管理
- **AI 候选人推荐、面试问题生成、职位描述优化、薪资竞争力分析**
- 招聘数据统计看板

**管理员**

- 用户管理（增删改查、角色调整、密码重置、状态管理）
- 企业认证审核、职位审核
- 投递 / 面试 / 职位数据统计与可视化
- 角色权限与系统设置

## 业务流程

```mermaid
flowchart LR
    A[求职者注册] --> B[完善在线简历]
    B --> C[搜索 / 筛选职位]
    C --> D[在线投递]
    D --> E[招聘者筛选简历]
    E --> F[发起面试邀约]
    F --> G[候选人确认面试]
    G --> H[面试反馈与录用]
    B -. AI 简历优化 .-> B
    C -. AI 职位匹配 .-> C
    E -. AI 候选人推荐 .-> E
```

## 技术栈

| 类别 | 技术 | 说明 |
| --- | --- | --- |
| 前端框架 | Vue 3.5、Vite 7 | 组合式 API + 快速构建 |
| UI 组件 | Element Plus 2.11 | 统一的后台与前台组件规范 |
| 状态管理 | Pinia 3 | 用户、职位、简历等模块化状态 |
| 路由 | Vue Router 4 | 路由懒加载与登录、角色守卫 |
| 数据可视化 | ECharts 6 | 投递、面试、职位统计图表 |
| 富文本 | wangEditor | 职位描述与简历内容编辑 |
| 后端框架 | Java 21、Spring Boot 3.4 | RESTful 接口与分层架构 |
| 安全认证 | Spring Security + JWT | 无状态登录与角色权限控制 |
| 数据访问 | MyBatis-Plus 3.5 | 通用 CRUD 与分页查询 |
| 实时通信 | WebSocket | 站内消息即时推送 |
| 数据存储 | MySQL 8.0、Redis | 业务数据持久化与缓存 |
| AI 能力 | Spring AI 1.0 | 兼容 OpenAI 协议，支持流式输出 |
| 接口文档 | Knife4j（OpenAPI 3） | 在线接口调试与文档 |

## 项目结构

```text
zhipin-link/
├── frontend/                    # 前端工程（Vue 3 + Vite）
│   ├── src/api/                 # 接口请求封装
│   ├── src/components/          # 公共组件（AI 组件、编辑器、聊天等）
│   ├── src/layouts/             # 前台 / 后台布局
│   ├── src/router/              # 路由与登录、角色守卫
│   ├── src/stores/              # Pinia 状态管理
│   ├── src/styles/              # 全局样式与主题
│   ├── src/utils/               # 请求、WebSocket、图片处理等工具
│   └── src/views/               # 页面：jobseeker / recruiter / admin
├── backend/                     # 后端工程（Spring Boot）
│   ├── controller/              # REST 接口
│   ├── service/                 # 业务逻辑与实现
│   ├── mapper/                  # MyBatis-Plus 数据访问
│   ├── entity/ dto/             # 实体与传输对象
│   ├── config/                  # AI、Redis、WebSocket、Swagger 等配置
│   ├── security/                # JWT 过滤器与角色权限注解
│   ├── websocket/               # 站内消息 WebSocket 处理
│   └── utils/                   # JWT、JSON、统一响应等工具
└── sql/                         # 数据库结构与演示数据
```

## 数据库设计

| 表名 | 说明 |
| --- | --- |
| `user` | 用户账号、角色、状态与个人信息 |
| `company` | 企业信息与企业认证状态 |
| `job` | 职位信息、薪资范围与上下架状态 |
| `resume` | 在线简历内容与求职意向 |
| `application` | 投递记录与投递状态流转 |
| `interview` | 面试邀约、时间地点与面试状态 |
| `chat_message` | 求职者与招聘者的站内消息 |
| `job_favorite` | 职位收藏关系 |
| `file_info` | 头像、附件等上传文件信息 |
| `ai_chat_session` | AI 对话会话 |
| `ai_chat_message` | AI 对话消息记录 |

## AI 能力

| 功能 | 使用角色 | 说明 |
| --- | --- | --- |
| 简历优化 | 求职者 | 针对目标职位优化简历描述与亮点 |
| 自我评价生成 | 求职者 | 根据经历自动生成自我评价 |
| 职位匹配度分析 | 求职者 | 分析简历与职位的匹配程度并给出建议 |
| 候选人推荐 | 招聘者 | 根据职位要求推荐合适的投递者 |
| 面试问题生成 | 招聘者 | 结合职位与候选人背景生成面试题 |
| 职位描述优化 | 招聘者 | 优化职位描述的表达与吸引力 |
| 薪资竞争力分析 | 招聘者 | 结合职位信息给出薪资参考建议 |
| AI 对话助手 | 全部角色 | 基于大模型的流式对话问答 |

## 环境要求

| 软件 | 版本要求 |
| --- | --- |
| JDK | 21 |
| Maven | 3.8+ |
| Node.js | 20.19+ 或 22.12+ |
| MySQL | 8.0+ |
| Redis | 6.0+ |

## 配置说明

后端敏感配置统一通过环境变量注入，未设置时使用本地开发默认值，避免密钥进入代码仓库。

| 变量 | 说明 | 默认值 |
| --- | --- | --- |
| `SERVER_PORT` | 后端服务端口 | `8006` |
| `DB_URL` | MySQL 连接串 | `jdbc:mysql://127.0.0.1:3306/job_hunt_hub` |
| `DB_USERNAME` | 数据库用户名 | `root` |
| `DB_PASSWORD` | 数据库密码 | `123456` |
| `REDIS_HOST` | Redis 地址 | `127.0.0.1` |
| `REDIS_PORT` | Redis 端口 | `6379` |
| `REDIS_PASSWORD` | Redis 密码 | `123456` |
| `REDIS_SSL` | Redis 是否启用 TLS（云实例通常需要） | `false` |
| `JWT_SECRET` | JWT 签名密钥，生产环境必须修改 | 开发默认值 |
| `UPLOAD_PATH` | 文件上传目录 | `${user.dir}/uploads/` |
| `SILICONFLOW_API_KEY` | 大模型服务密钥，未配置时 AI 功能不可用 | 空 |
| `AI_BASE_URL` | 大模型服务地址（OpenAI 兼容） | `https://api.siliconflow.cn` |

## 部署方案

项目采用前后端分离部署，以下为推荐的免费额度组合，适合演示与学习：

| 模块 | 推荐平台 | 说明 |
| --- | --- | --- |
| 前端 | Vercel | 静态站点托管，推送后自动构建 |
| 后端 | Render | Docker 方式部署，适配平台注入的 `PORT` |
| 数据库 | TiDB Cloud Serverless | 兼容 MySQL 协议，提供免费额度 |
| 缓存 | Upstash Redis | 需开启 TLS（`REDIS_SSL=true`） |

> 免费实例存在空闲休眠、容器文件系统临时化等限制，首次访问可能需要等待冷启动。

## 效果截图

> 截图整理中，即将补充求职者端、招聘者端与管理后台的核心界面，敬请期待。

## 源代码

完整源代码已开源，欢迎访问：
👉 [HWFYQ/zhipin-link-source](https://github.com/HWFYQ/zhipin-link-source)

如对项目感兴趣、希望交流技术方案或洽谈合作，欢迎通过以下方式联系：
GitHub：[@HWFYQ](https://github.com/HWFYQ)

## 说明

本项目为个人学习与技术实践作品，仅用于学习交流，不用于任何商业用途。

- 仓库及文档中出现的用户、企业、职位、简历、投递、面试等数据均为虚构的演示数据，与任何真实个人或企业无关。
- 项目所使用的第三方开源组件、图标与字体，版权归其各自作者所有。
- 如需将本项目用于商业用途、二次分发或对外提供服务，请先与作者联系并取得授权。
- 项目仍在持续迭代中，功能与文档可能随版本调整，欢迎交流与建议。
