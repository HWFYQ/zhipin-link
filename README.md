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

> 智聘Link 是一个覆盖 **求职者、招聘者、管理员** 三类角色的招聘求职平台，基于 Vue 3 + Spring Boot 3 + Spring AI 构建，覆盖职位发布、简历投递、面试邀约、消息沟通等完整业务闭环，并接入大模型能力辅助简历优化、职位推荐、候选人评估与招聘决策。

> 本仓库为项目的**公开展示页**，用于介绍项目功能与技术方案。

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

## 技术栈

| 类别 | 技术 |
| --- | --- |
| 前端 | Vue 3.5、Vite 7、Element Plus 2.11、Pinia 3、Vue Router 4、Axios、ECharts 6、wangEditor |
| 后端 | Java 21、Spring Boot 3.4、Spring Security + JWT、MyBatis-Plus 3.5、WebSocket |
| 数据存储 | MySQL 8.0、Redis |
| AI 能力 | Spring AI 1.0（OpenAI 兼容协议），对接大模型，支持 AI 对话流式输出 |
| 接口文档 | Knife4j（OpenAPI 3） |

## 项目结构

```text
zhipin-link/
├── frontend/                  # 前端工程（Vue 3）
│   ├── src/api/               # 接口请求封装
│   ├── src/components/        # 公共组件
│   ├── src/layouts/           # 前台 / 后台布局
│   ├── src/router/            # 路由与登录、角色守卫
│   ├── src/stores/            # Pinia 状态管理
│   └── src/views/             # 页面：jobseeker / recruiter / admin
├── backend/                   # 后端工程（Spring Boot）
│   ├── controller/            # REST 接口
│   ├── service/               # 业务逻辑
│   ├── mapper/                # MyBatis-Plus 数据访问
│   ├── config/                # AI、Redis、WebSocket、Swagger 等配置
│   └── security/              # JWT 过滤器与权限控制
└── sql/                       # 数据库结构与演示数据
```

## 效果截图

> 截图整理中，即将补充求职者端、招聘者端与管理后台的核心界面，敬请期待。

## 在线体验

> 公网站点部署中，即将开放。

## 关于源码

完整源代码在私有仓库 `zhipin-link-source` 中维护，暂不公开。

如对项目感兴趣、希望交流技术方案或洽谈合作，欢迎通过以下方式联系：
GitHub：[@HWFYQ](https://github.com/HWFYQ)

## 说明

本项目仅用于学习与交流，项目中涉及的用户、企业、职位等信息均为演示数据。
