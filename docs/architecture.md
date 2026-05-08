# 项目架构文档

---

## 一、项目概述

本项目为前后端分离的RealWorld社交博客应用，完整实现了RealWorld官方API规范的所有功能。

### 核心功能

- 用户注册、登录、JWT Token验证
- 用户个人资料管理、头像上传
- 用户关注/取消关注
- 文章发布、编辑、删除
- 文章列表（按标签、作者、收藏筛选，Feed流）
- 文章点赞/取消点赞
- 文章评论（添加、删除、列表）
- 标签管理（获取热门标签，多标签筛选）
- 分页功能

---

## 二、技术选型

### 2.1 后端技术栈

| 技术 | 版本 | 用途 |
|------|------|------|
| Spring Boot | 2.6.7 | 后端框架 |
| Spring Data JPA | 2.6.x | ORM框架，数据访问 |
| Spring Security | 2.6.x | 安全认证与授权 |
| H2 Database | - | 开发环境内置数据库 |
| jjwt | 0.11.4 | JWT Token生成与验证 |
| Lombok | - | 简化Java代码 |
| Gradle | 7.4.1 | 项目构建工具 |

### 2.2 前端技术栈

| 技术 | 版本 | 用途 |
|------|------|------|
| Vue | 3.5.25 | 前端UI框架 |
| Vite | 7.3.1 | 构建工具与开发服务器 |
| Vue Router | 4.6.4 | 客户端路由 |
| Axios | 1.7.7 | HTTP客户端 |
| TypeScript | 5.6.2 | 静态类型检查 |
| @vitejs/plugin-vue | 6.0.2 | Vite Vue插件 |
| Ionicons | - | 图标库 |

### 2.3 开发环境要求

- **JDK**: Java 11+
- **Node.js**: 18.x+
- **包管理器**: npm 或 yarn

---

## 三、模块划分

### 3.1 整体架构

```
┌─────────────────────────────────────────────────────────┐
│                        前端 (Vue 3)                       │
│  ┌──────────┐  ┌──────────┐  ┌──────────┐  ┌──────────┐  │
│  │ 用户认证 │  │  文章管理  │  │  评论管理  │  │ 个人资料  │  │
│  └──────────┘  └──────────┘  └──────────┘  └──────────┘  │
└─────────────────────────────────────────────────────────┘
                            │
                            │ REST API (JSON)
                            │
┌─────────────────────────────────────────────────────────┐
│                      后端 (Spring Boot)                   │
│  ┌───────────────────────────────────────────────────┐  │
│  │              Spring Security + JWT                │  │
│  └───────────────────────────────────────────────────┘  │
│  ┌──────────┐  ┌──────────┐  ┌──────────┐  ┌──────────┐  │
│  │ 用户模块   │  │  文章模块   │  │  评论模块   │  │  关注模块   │  │
│  └──────────┘  └──────────┘  └──────────┘  └──────────┘  │
│  ┌───────────────────────────────────────────────────┐  │
│  │              Spring Data JPA + H2                 │  │
│  └───────────────────────────────────────────────────┘  │
└─────────────────────────────────────────────────────────┘
```

### 3.2 后端模块结构

```
backend/src/main/java/io/zoooohs/realworld/
├── RealWorldApplication.java          # 启动类
├── configuration/                     # 配置类
│   ├── CorsConfiguration.java         # 跨域配置
│   └── JPAAuditingConfiguration.java  # JPA审计配置
├── exception/                         # 异常处理
│   ├── AppException.java
│   ├── AppExceptionHandler.java
│   ├── Error.java
│   └── ErrorMessages.java
├── security/                          # 安全认证
│   ├── AuthUserDetails.java
│   ├── AuthenticationProvider.java
│   ├── JWTAuthFilter.java
│   ├── JwtUtils.java
│   ├── JwtUtilsConfiguration.java
│   ├── UserDetailsServiceImpl.java
│   └── WebSecurityConfiguration.java
└── domain/                            # 业务领域
    ├── common/
    │   └── entity/
    │       └── BaseEntity.java
    ├── user/                          # 用户模块
    │   ├── controller/
    │   │   ├── UserController.java
    │   │   └── UsersController.java
    │   ├── dto/
    │   │   └── UserDto.java
    │   ├── entity/
    │   │   └── UserEntity.java
    │   ├── repository/
    │   │   └── UserRepository.java
    │   └── service/
    │       ├── UserService.java
    │       └── UserServiceImpl.java
    ├── article/                       # 文章模块
    │   ├── controller/
    │   │   └── ArticlesController.java
    │   ├── dto/
    │   │   ├── ArticleDto.java
    │   │   └── CommentDto.java
    │   ├── entity/
    │   │   ├── ArticleEntity.java
    │   │   ├── CommentEntity.java
    │   │   └── FavoriteEntity.java
    │   ├── model/
    │   │   ├── ArticleQueryParam.java
    │   │   └── FeedParams.java
    │   ├── repository/
    │   │   ├── ArticleRepository.java
    │   │   ├── CommentRepository.java
    │   │   └── FavoriteRepository.java
    │   └── service/
    │       ├── ArticleService.java
    │       ├── ArticleServiceImpl.java
    │       ├── CommentService.java
    │       └── CommentServiceImpl.java
    ├── profile/                       # 个人资料模块
    │   ├── controller/
    │   │   └── ProfilesController.java
    │   ├── dto/
    │   │   └── ProfileDto.java
    │   ├── entity/
    │   │   └── FollowEntity.java
    │   ├── repository/
    │   │   └── FollowRepository.java
    │   └── service/
    │       ├── ProfileService.java
    │       └── ProfileServiceImpl.java
    └── tag/                           # 标签模块
        ├── controller/
        │   └── TagController.java
        ├── dto/
        │   └── TagDto.java
        ├── entity/
        │   └── ArticleTagRelationEntity.java
        ├── repository/
        │   └── TagRepository.java
        └── service/
            ├── TagService.java
            └── TagServiceImpl.java
```

### 3.3 前端模块结构

```
frontend/
├── public/
│   └── default-avatar.svg            # 默认头像
└── src/
    ├── api/                          # API接口层
    │   ├── index.ts                  # Axios实例配置
    │   ├── types.ts                  # TypeScript类型定义
    │   ├── user.ts                   # 用户API
    │   ├── article.ts                # 文章API
    │   ├── comment.ts                # 评论API
    │   ├── favorite.ts               # 点赞API
    │   ├── profile.ts                # 个人资料API
    │   └── tag.ts                    # 标签API
    ├── components/                   # 公共组件
    │   └── ArticlePreview.vue        # 文章预览组件
    ├── views/                        # 页面组件
    │   ├── Home.vue                  # 首页
    │   ├── Login.vue                 # 登录页
    │   ├── Register.vue              # 注册页
    │   ├── Editor.vue                # 文章编辑页
    │   ├── Article.vue               # 文章详情页
    │   ├── Profile.vue               # 个人资料页
    │   └── Settings.vue              # 设置页
    ├── router/                       # 路由配置
    │   └── index.ts
    ├── App.vue                       # 根组件
    ├── main.ts                       # 入口文件
    └── style.css                     # 全局样式
```

---

## 四、前后端交互

### 4.1 认证机制

- **认证方式**: JWT (JSON Web Token)
- **Token传递**: HTTP请求头 `Authorization: Token {token}`
- **Token存储**: 前端 localStorage
- **Token有效期**: 约50分钟
- **Token内容**: 仅存储 userId 和 username，不包含敏感信息

### 4.2 API接口规范

所有接口严格遵循RealWorld官方API规范（openapi.yml）。

#### 核心接口列表

| 接口 | 方法 | 说明 | 认证 |
|------|------|------|------|
| `/users` | POST | 用户注册 | 否 |
| `/users/login` | POST | 用户登录 | 否 |
| `/user` | GET | 获取当前用户信息 | 是 |
| `/user` | PUT | 更新当前用户信息 | 是 |
| `/profiles/{username}` | GET | 获取用户资料 | 可选 |
| `/profiles/{username}/follow` | POST | 关注用户 | 是 |
| `/profiles/{username}/follow` | DELETE | 取消关注 | 是 |
| `/articles` | GET | 获取文章列表 | 可选 |
| `/articles/feed` | GET | 获取Feed流 | 是 |
| `/articles` | POST | 发布文章 | 是 |
| `/articles/{slug}` | GET | 获取文章详情 | 可选 |
| `/articles/{slug}` | PUT | 更新文章 | 是 |
| `/articles/{slug}` | DELETE | 删除文章 | 是 |
| `/articles/{slug}/favorite` | POST | 点赞文章 | 是 |
| `/articles/{slug}/favorite` | DELETE | 取消点赞 | 是 |
| `/articles/{slug}/comments` | GET | 获取评论列表 | 可选 |
| `/articles/{slug}/comments` | POST | 添加评论 | 是 |
| `/articles/{slug}/comments/{id}` | DELETE | 删除评论 | 是 |
| `/tags` | GET | 获取标签列表 | 否 |

### 4.3 响应格式

#### 成功响应

```json
{
  "user": {
    "email": "jake@jake.jake",
    "token": "jwt.token.here",
    "username": "jake",
    "bio": "I work at statefarm",
    "image": null
  }
}
```

#### 错误响应

```json
{
  "errors": {
    "email": ["can't be blank"],
    "password": ["can't be blank"]
  }
}
```

### 4.4 跨域配置

后端已配置CORS支持，允许前端域名访问。

---

## 五、数据库表结构

### 5.1 数据库表一览

| 表名 | 用途 |
|------|------|
| users | 用户信息 |
| articles | 文章信息 |
| comments | 文章评论 |
| favorites | 文章点赞记录 |
| follows | 用户关注记录 |
| article_tag_relation | 文章标签关联 |

### 5.2 详细表结构

#### users表

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | BIGINT | PK, AUTO_INCREMENT | 主键 |
| username | VARCHAR | NOT NULL, UNIQUE | 用户名 |
| email | VARCHAR | NOT NULL, UNIQUE | 邮箱 |
| password | VARCHAR | NOT NULL | BCrypt加密密码 |
| bio | TEXT | NULLABLE | 个人简介 |
| image | VARCHAR | NULLABLE | 头像URL |
| created_at | DATETIME | NOT NULL | 创建时间 |
| updated_at | DATETIME | NOT NULL | 更新时间 |

#### articles表

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | BIGINT | PK, AUTO_INCREMENT | 主键 |
| slug | VARCHAR | NOT NULL, UNIQUE | URL友好标识 |
| title | VARCHAR | NOT NULL | 标题 |
| description | VARCHAR | NOT NULL | 描述 |
| body | TEXT | NOT NULL | 正文 |
| author_id | BIGINT | FK, NOT NULL | 作者ID |
| created_at | DATETIME | NOT NULL | 创建时间 |
| updated_at | DATETIME | NOT NULL | 更新时间 |

#### comments表

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | BIGINT | PK, AUTO_INCREMENT | 主键 |
| body | TEXT | NOT NULL | 评论内容 |
| author_id | BIGINT | FK, NOT NULL | 作者ID |
| article_id | BIGINT | FK, NOT NULL | 文章ID |
| created_at | DATETIME | NOT NULL | 创建时间 |
| updated_at | DATETIME | NOT NULL | 更新时间 |

#### favorites表

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | BIGINT | PK, AUTO_INCREMENT | 主键 |
| user_id | BIGINT | FK, NOT NULL | 用户ID |
| article_id | BIGINT | FK, NOT NULL | 文章ID |
| created_at | DATETIME | NOT NULL | 创建时间 |
| updated_at | DATETIME | NOT NULL | 更新时间 |

#### follows表

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | BIGINT | PK, AUTO_INCREMENT | 主键 |
| follower | BIGINT | FK, NOT NULL | 关注者ID |
| followee | BIGINT | FK, NOT NULL | 被关注者ID |
| created_at | DATETIME | NOT NULL | 创建时间 |
| updated_at | DATETIME | NOT NULL | 更新时间 |

**唯一约束**: (follower, followee) 组合唯一，防止重复关注

#### article_tag_relation表

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | BIGINT | PK, AUTO_INCREMENT | 主键 |
| tag | VARCHAR | NOT NULL | 标签名称 |
| article_id | BIGINT | FK, NOT NULL | 文章ID |
| created_at | DATETIME | NOT NULL | 创建时间 |
| updated_at | DATETIME | NOT NULL | 更新时间 |

### 5.3 表关系图

```
users (1) ----< (N) articles
users (1) ----< (N) comments
users (1) ----< (N) favorites
users (1) ----< (N) follows (as follower)
users (1) ----< (N) follows (as followee)

articles (1) ----< (N) comments
articles (1) ----< (N) favorites
articles (1) ----< (N) article_tag_relation
```

---

## 六、关键设计要点

### 6.1 Slug生成

- 将标题转换为URL友好格式（字母、数字、连字符）
- 处理中文标题（使用拼音转换）
- 处理重复标题（添加递增数字后缀）

### 6.2 N+1查询优化

- 使用 `@EntityGraph` 注解一次性加载关联数据
- 避免在循环中进行数据库查询

### 6.3 权限控制

- 只能编辑/删除自己的文章
- 只能删除自己的评论
- 关注/点赞需要登录

### 6.4 标签筛选

- 支持多标签并列选择
- 使用AND逻辑：文章必须包含所有选中的标签
- 切换Feed类型时保留标签选中状态

---

## 七、更多参考

- [project-analysis.md](./project-analysis.md) - 完整的项目分析文档
- [openapi.yml](./openapi.yml) - RealWorld官方API规范
- [ai-usage.md](./ai-usage.md) - AI使用全记录

