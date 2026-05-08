# RealWorld Conduit

一个基于 Spring Boot + Vue 3 的前后端分离社交博客应用，完整实现了 RealWorld 官方 API 规范。

---

## 项目简介

本项目是 RealWorld 规范的完整实现，包含用户认证、文章管理、评论、点赞、关注等核心功能，是一个典型的现代 Web 应用开发案例。

### 作者信息

- **作者**: 汤小波
- **班级**: 23计科三班
- **课程**: Java Web项目实训
- **性质**: 课程作业，仅供学习交流

---

## 技术栈

### 后端

- **框架**: Spring Boot 2.6.7
- **ORM**: Spring Data JPA
- **安全**: Spring Security + JWT
- **数据库**: H2 Database (开发环境)
- **构建工具**: Gradle 7.4.1
- **JDK**: Java 11+

### 前端

- **框架**: Vue 3.5.25
- **构建工具**: Vite 7.3.1
- **路由**: Vue Router 4.6.4
- **HTTP客户端**: Axios 1.7.7
- **类型系统**: TypeScript 5.6.2
- **图标库**: Ionicons

---

## 功能特性

- ✅ 用户注册、登录、JWT Token验证
- ✅ 用户个人资料管理、头像上传
- ✅ 用户关注/取消关注
- ✅ 文章发布、编辑、删除
- ✅ 文章列表（按标签、作者、收藏筛选，Feed流）
- ✅ 文章点赞/取消点赞
- ✅ 文章评论（添加、删除、列表）
- ✅ 标签管理（获取热门标签，多标签筛选）
- ✅ 分页功能（上一页/下一页，智能页码显示）
- ✅ 全局页脚
- ✅ 统一默认头像

---

## 快速开始

### 前置要求

- **JDK**: 11 或更高版本
- **Node.js**: 18.x 或更高版本
- **npm**: 或 yarn 包管理器

### 后端启动

1. 进入后端目录：

```bash
cd backend
```

2. 使用 Gradle 启动后端服务：

Windows:
```bash
gradlew.bat bootRun
```

Linux/Mac:
```bash
./gradlew bootRun
```

3. 后端服务将在 `http://localhost:8082/api` 启动

### 前端启动

1. 进入前端目录：

```bash
cd frontend
```

2. 安装依赖：

```bash
npm install
```

3. 启动开发服务器：

```bash
npm run dev
```

4. 前端将在 `http://localhost:5173` 启动

---

## 项目结构

```
realworld-conduit-final/
├── backend/              # Spring Boot 后端项目
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/io/zoooohs/realworld/
│   │   │   │   ├── configuration/     # 配置类
│   │   │   │   ├── exception/         # 异常处理
│   │   │   │   ├── security/          # 安全认证
│   │   │   │   └── domain/            # 业务领域
│   │   │   └── resources/
│   │   │       └── application.yaml   # 配置文件
│   │   └── test/
│   ├── build.gradle
│   └── gradlew
├── frontend/             # Vue 3 前端项目
│   ├── src/
│   │   ├── api/          # API接口层
│   │   ├── components/   # 公共组件
│   │   ├── views/        # 页面组件
│   │   ├── router/       # 路由配置
│   │   ├── App.vue
│   │   └── main.ts
│   ├── package.json
│   └── vite.config.ts
├── docs/                 # 项目文档
│   ├── architecture.md   # 架构文档
│   ├── ai-usage.md       # AI使用记录
│   └── screenshots/
├── openapi.yml           # RealWorld官方API规范
├── project-analysis.md   # 项目分析文档
├── seed-data.js          # 数据初始化脚本
└── README.md
```

---

## API 文档

所有 API 接口严格遵循 RealWorld 官方规范，详见：
- [openapi.yml](./openapi.yml) - 完整的 API 规范
- [docs/architecture.md](./docs/architecture.md) - 架构文档中的接口说明

### 核心接口

| 接口 | 方法 | 说明 |
|------|------|------|
| `/users` | POST | 用户注册 |
| `/users/login` | POST | 用户登录 |
| `/user` | GET/PUT | 获取/更新当前用户 |
| `/articles` | GET/POST | 获取文章列表/发布文章 |
| `/articles/{slug}` | GET/PUT/DELETE | 文章详情/编辑/删除 |
| `/articles/{slug}/comments` | GET/POST | 评论列表/添加评论 |
| `/profiles/{username}` | GET | 获取用户资料 |
| `/tags` | GET | 获取标签列表 |

---

## AI 使用总结

本项目在开发过程中大量使用 AI 辅助开发，完整记录见 [docs/ai-usage.md](./docs/ai-usage.md)。

### AI 使用记录概览

项目共记录了 **27 条** AI 使用记录，涵盖以下方面：

#### 1. 项目初始化（3条）
- Git 仓库初始化与 7 段提交模板绑定
- 后端 Spring Boot 项目初始化与配置
- 前端 Vue 3 + Vite 项目初始化

#### 2. 核心功能开发（12条）
- 用户认证模块（后端 + 前端）
- 文章模块（后端 + 前端）
- 评论、点赞、关注、标签模块

#### 3. Bug 修复（7条）
- 前端状态更新问题
- 按钮显示与样式问题
- 头像显示问题
- 标签筛选逻辑问题

#### 4. 功能增强（5条）
- 多标签筛选功能
- 分页组件优化
- 页脚添加
- 头像统一处理
- 样式优化

### AI 辅助开发的优势

1. **快速搭建**: AI 帮助快速生成项目骨架和基础代码
2. **规范遵循**: AI 能够准确理解并遵循 RealWorld 官方 API 规范
3. **问题解决**: 遇到 bug 时，AI 能够快速分析并提供解决方案
4. **效率提升**: 重复性工作交给 AI，专注于核心业务逻辑

### 关键成功经验

1. **先看现有代码**: 让 AI 先阅读项目代码，保持风格一致
2. **明确规范**: 强调 RealWorld 官方 API 规范的重要性
3. **提示边界情况**: 明确告知 AI 需要处理的异常情况
4. **强调安全**: 提醒 AI 注意安全最佳实践

---

## 文档索引

- [README.md](./README.md) - 项目说明（本文档）
- [docs/architecture.md](./docs/architecture.md) - 详细架构文档
  - 技术选型
  - 模块划分
  - 前后端交互
  - 数据库表结构
- [docs/ai-usage.md](./docs/ai-usage.md) - AI使用全记录
- [docs/project-analysis.md](./docs/project-analysis.md) - 完整项目分析文档
- [docs/openapi.yml](./docs/openapi.yml) - RealWorld官方API规范

---

## 许可证

本项目为课程作业，仅供学习交流使用。

---

## 致谢

- RealWorld 官方提供的 API 规范
- Trae AI 提供的智能开发辅助
