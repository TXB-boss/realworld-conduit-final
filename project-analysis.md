# RealWorld 项目分析文档

---

## 一、项目基本信息

### 1.1 项目概述
- **项目名称**：RealWorld Conduit（前后端分离版本）
- **项目类型**：RealWorld 前后端分离 Web 应用
- **核心业务**：社交博客平台，提供文章发布、评论、点赞、关注等功能

### 1.2 完整功能清单
- 用户认证与授权（注册、登录、JWT Token 验证）
- 用户个人资料管理（查看、编辑、头像更新）
- 用户关注/取消关注功能
- 文章管理（发布、编辑、删除、查看详情）
- 文章列表（按标签、作者、收藏筛选，Feed 流）
- 文章点赞/取消点赞
- 文章评论（添加、删除、列表）
- 标签管理（获取热门标签）

### 1.3 规范遵循
- **符合规范**：RealWorld 官方 API 规范
- **规范版本**：OpenAPI 3.1.0（基于 `openapi.yml`）
- **核心标准**：完整实现了 RealWorld 规范中定义的所有接口和数据格式

---

## 二、前后端技术栈全量说明

### 2.1 前端工程（frontend/txb）

| 技术类型 | 技术名称 | 版本号 | 用途 |
|---------|---------|-------|------|
| 核心框架 | Vue | ^3.5.25 | 前端 UI 框架 |
| 构建工具 | Vite | ^7.3.1 | 项目构建与开发工具 |
| 路由管理 | Vue Router | ^4.6.4 | 客户端路由 |
| HTTP 客户端 | Axios | ^1.7.7 | API 请求 |
| 类型系统 | TypeScript | ^5.9.3 | 静态类型检查 |
| Vue 插件 | @vitejs/plugin-vue | ^6.0.2 | Vite Vue 支持 |
| Vue JSX 插件 | @vitejs/plugin-vue-jsx | ^5.1.5 | Vite Vue JSX 支持 |
| Node 类型 | @types/node | ^25.5.0 | Node.js 类型定义 |

#### 运行环境要求
- Node.js 版本：支持 ES Module 的版本（建议 18.x+）
- 包管理器：npm 或 yarn 或 pnpm

#### 项目脚本
```json
{
  "dev": "vite",
  "build": "vite build",
  "preview": "vite preview"
}
```

### 2.2 后端工程（backend）

| 技术类型 | 技术名称 | 版本号 | 用途 |
|---------|---------|-------|------|
| 核心框架 | Spring Boot | 2.6.7 | 后端主框架 |
| ORM 框架 | Spring Data JPA | 2.6.x | 数据库操作 |
| 安全框架 | Spring Security | 2.6.x | 认证与授权 |
| 数据库（默认） | H2 Database | 内置 | 本地开发测试 |
| 数据库（可选） | MariaDB | 依赖提供 | 生产环境数据库 |
| JWT 库 | jjwt | 0.11.4 | JWT Token 生成与验证 |
| 工具库 | Lombok | 依赖提供 | 简化 Java 代码 |
| 构建工具 | Gradle | 7.4.1 | 项目构建 |

#### 运行环境要求
- JDK 版本：Java 11
- 构建工具：Gradle 7.4.1（内置 gradlew 可直接使用）

#### 项目脚本
```shell
./gradlew bootRun  # 运行本地服务
./gradlew test     # 运行测试
```

#### 配置信息
- 服务端口：8082
- 上下文路径：/api
- H2 Console 路径：/h2-console（启用状态）
- JWT 签名密钥：signKey012345678901234567890123456789
- JWT 有效期：3,000,000 ms（约 50 分钟）

---

## 三、项目完整目录结构

### 3.1 项目根目录整体结构

```
realworld/
├── backend/              # 后端工程（Spring Boot）
├── frontend/             # 前端工程（Vue 3）
├── openapi.yml           # RealWorld 官方 API 规范
├── package.json          # 根目录 package.json
├── style_replacement_plan.md
├── styles (1).css
└── 需求分析.docx
```

### 3.2 前端工程完整目录树

```
frontend/txb/
├── public/               # 静态资源
│   ├── index.html
│   ├── vite.svg
│   └── OIP-C.jpg
├── src/                  # 源代码
│   ├── api/             # API 接口层
│   │   ├── index.ts     # Axios 实例配置
│   │   ├── types.ts     # TypeScript 类型定义
│   │   ├── user.ts      # 用户相关 API
│   │   ├── article.ts   # 文章相关 API
│   │   ├── profile.ts   # 个人资料相关 API
│   │   ├── tag.ts       # 标签相关 API
│   │   └── services.ts  # 服务封装
│   ├── components/      # 公共组件
│   │   └── Layout.vue   # 布局组件
│   ├── views/           # 页面组件
│   │   ├── Home.vue     # 首页
│   │   ├── Login.vue    # 登录页
│   │   ├── Register.vue # 注册页
│   │   ├── Editor.vue   # 文章编辑页
│   │   ├── Article.vue  # 文章详情页
│   │   ├── Profile.vue  # 个人资料页
│   │   ├── Settings.vue # 设置页
│   │   └── BatchTool.vue # 批量工具页
│   ├── router/          # 路由配置
│   │   └── index.ts
│   ├── App.vue          # 根组件
│   ├── main.ts          # 入口文件
│   ├── style.css        # 全局样式
│   └── vite-env.d.ts    # Vite 类型声明
├── dist/                # 构建产物
├── .gitignore
├── package.json
├── package-lock.json
├── tsconfig.json
├── tsconfig.node.json
├── vite.config.ts
└── README.md
```

### 3.3 后端工程完整目录树

```
backend/
├── src/
│   ├── main/
│   │   ├── java/io/zoooohs/realworld/
│   │   │   ├── RealWorldApplication.java       # 启动类
│   │   │   ├── configuration/                   # 配置类
│   │   │   │   ├── CorsConfiguration.java       # CORS 配置
│   │   │   │   └── JPAAuditingConfiguration.java # JPA 审计配置
│   │   │   ├── exception/                       # 异常处理
│   │   │   │   ├── AppException.java
│   │   │   │   ├── AppExceptionHandler.java
│   │   │   │   ├── Error.java
│   │   │   │   └── ErrorMessages.java
│   │   │   ├── security/                        # 安全认证
│   │   │   │   ├── AuthUserDetails.java
│   │   │   │   ├── AuthenticationProvider.java
│   │   │   │   ├── JWTAuthFilter.java
│   │   │   │   ├── JwtUtils.java
│   │   │   │   ├── JwtUtilsConfiguration.java
│   │   │   │   ├── UserDetailsServiceImpl.java
│   │   │   │   └── WebSecurityConfiguration.java
│   │   │   └── domain/                          # 业务领域
│   │   │       ├── common/
│   │   │       │   └── entity/
│   │   │       │       └── BaseEntity.java
│   │   │       ├── user/                        # 用户模块
│   │   │       │   ├── controller/
│   │   │       │   │   ├── UserController.java
│   │   │       │   │   └── UsersController.java
│   │   │       │   ├── dto/
│   │   │       │   │   └── UserDto.java
│   │   │       │   ├── entity/
│   │   │       │   │   └── UserEntity.java
│   │   │       │   ├── repository/
│   │   │       │   │   └── UserRepository.java
│   │   │       │   └── service/
│   │   │       │       ├── UserService.java
│   │   │       │       └── UserServiceImpl.java
│   │   │       ├── article/                     # 文章模块
│   │   │       │   ├── controller/
│   │   │       │   │   └── ArticlesController.java
│   │   │       │   ├── dto/
│   │   │       │   │   ├── ArticleDto.java
│   │   │       │   │   └── CommentDto.java
│   │   │       │   ├── entity/
│   │   │       │   │   ├── ArticleEntity.java
│   │   │       │   │   ├── CommentEntity.java
│   │   │       │   │   └── FavoriteEntity.java
│   │   │       │   ├── model/
│   │   │       │   │   ├── ArticleQueryParam.java
│   │   │       │   │   └── FeedParams.java
│   │   │       │   ├── repository/
│   │   │       │   │   ├── ArticleRepository.java
│   │   │       │   │   ├── CommentRepository.java
│   │   │       │   │   └── FavoriteRepository.java
│   │   │       │   └── servie/
│   │   │       │       ├── ArticleService.java
│   │   │       │       ├── ArticleServiceImpl.java
│   │   │       │       ├── CommentService.java
│   │   │       │       └── CommentServiceImpl.java
│   │   │       ├── profile/                     # 个人资料模块
│   │   │       │   ├── controller/
│   │   │       │   │   └── ProfilesController.java
│   │   │       │   ├── dto/
│   │   │       │   │   └── ProfileDto.java
│   │   │       │   ├── entity/
│   │   │       │   │   └── FollowEntity.java
│   │   │       │   ├── repository/
│   │   │       │   │   └── FollowRepository.java
│   │   │       │   └── service/
│   │   │       │       ├── ProfileService.java
│   │   │       │       └── ProfileServiceImpl.java
│   │   │       └── tag/                         # 标签模块
│   │   │           ├── controller/
│   │   │           │   └── TagController.java
│   │   │           ├── dto/
│   │   │           │   └── TagDto.java
│   │   │           ├── entity/
│   │   │           │   └── ArticleTagRelationEntity.java
│   │   │           ├── repository/
│   │   │           │   └── TagRepository.java
│   │   │           └── service/
│   │   │               ├── TagService.java
│   │   │               └── TagServiceImpl.java
│   │   └── resources/
│   │       └── application.yaml                  # 配置文件
│   └── test/                                    # 测试代码
│       └── java/io/zoooohs/realworld/
├── build/                  # 构建产物
├── gradle/                 # Gradle wrapper
├── .gitignore
├── build.gradle            # Gradle 构建脚本
├── settings.gradle
├── gradlew
├── gradlew.bat
└── README.md
```

### 3.4 核心目录用途说明

#### 前端核心目录
- `src/api/`：统一封装所有后端 API 调用，管理 Axios 实例
- `src/views/`：所有页面级组件，对应路由
- `src/router/`：Vue Router 配置，定义页面路由
- `src/components/`：公共组件库

#### 后端核心目录
- `domain/*/controller/`：REST 控制器，处理 HTTP 请求
- `domain/*/service/`：业务逻辑层，处理核心业务
- `domain/*/repository/`：数据访问层，继承 JpaRepository
- `domain/*/entity/`：JPA 实体类，映射数据库表
- `domain/*/dto/`：数据传输对象，用于请求/响应
- `security/`：安全认证相关配置与工具
- `exception/`：全局异常处理

---

## 四、模块划分与核心业务功能

### 4.1 整体业务模块划分

| 模块名称 | 业务功能 |
|---------|---------|
| 用户认证模块 | 用户注册、登录、JWT Token 验证、个人信息查看与修改 |
| 文章模块 | 文章发布、编辑、删除、列表查询、详情查看、Feed 流 |
| 评论模块 | 评论添加、删除、列表查询 |
| 点赞模块 | 文章点赞、取消点赞、点赞数统计 |
| 标签模块 | 标签列表获取、文章标签筛选 |
| 个人资料模块 | 用户资料查看、关注/取消关注 |

---

### 4.2 各模块详细拆解

#### 模块一：用户认证模块

##### 前端对应页面/组件
- `Login.vue`：登录页面
- `Register.vue`：注册页面
- `Settings.vue`：个人设置页面
- `Layout.vue`：全局布局（包含登录状态展示）

##### 后端对应组件
- **Controller**：`UserController.java`、`UsersController.java`
- **Service**：`UserService.java`、`UserServiceImpl.java`
- **Repository**：`UserRepository.java`
- **Entity**：`UserEntity.java`
- **DTO**：`UserDto.java`

##### 核心业务逻辑与功能点
1. **用户注册**
   - 验证用户名和邮箱唯一性
   - 密码加密存储（BCrypt）
   - 自动登录并返回 JWT Token
2. **用户登录**
   - 验证邮箱和密码
   - 生成并返回 JWT Token
3. **获取当前用户信息**
   - 根据 Token 解析用户身份
   - 返回用户详细信息
4. **更新用户信息**
   - 更新用户名、邮箱、密码、头像、个人简介
   - 重新生成 Token

##### 权限控制规则
- 注册、登录：无需认证
- 获取/更新当前用户：需要 Token 认证

---

#### 模块二：文章模块

##### 前端对应页面/组件
- `Home.vue`：首页（文章列表）
- `Editor.vue`：文章编辑页
- `Article.vue`：文章详情页
- `Profile.vue`：用户文章列表

##### 后端对应组件
- **Controller**：`ArticlesController.java`
- **Service**：`ArticleService.java`、`ArticleServiceImpl.java`
- **Repository**：`ArticleRepository.java`
- **Entity**：`ArticleEntity.java`
- **DTO**：`ArticleDto.java`

##### 核心业务逻辑与功能点
1. **发布文章**
   - 根据标题自动生成 Slug（URL 友好标识）
   - 存储文章标题、描述、内容、标签
2. **编辑文章**
   - 验证作者身份
   - 更新文章信息并重新生成 Slug
3. **删除文章**
   - 验证作者身份
   - 级联删除关联的评论、点赞、标签
4. **查看文章详情**
   - 根据 Slug 查询文章
   - 返回作者信息、标签列表、点赞状态
5. **文章列表查询**
   - 支持按标签、作者、收藏用户筛选
   - 支持分页（offset/limit）
6. **Feed 流**
   - 获取关注用户的文章
   - 支持分页

##### 权限控制规则
- 查看文章、列表、Feed：认证可选（未认证不显示点赞状态）
- 发布、编辑、删除文章：需要认证且只能操作自己的文章

---

#### 模块三：评论模块

##### 前端对应页面/组件
- `Article.vue`：评论列表与添加评论

##### 后端对应组件
- **Controller**：`ArticlesController.java`（评论相关接口）
- **Service**：`CommentService.java`、`CommentServiceImpl.java`
- **Repository**：`CommentRepository.java`
- **Entity**：`CommentEntity.java`
- **DTO**：`CommentDto.java`

##### 核心业务逻辑与功能点
1. **添加评论**
   - 关联文章和当前用户
   - 保存评论内容
2. **删除评论**
   - 验证作者身份
3. **获取评论列表**
   - 查询某文章的所有评论
   - 包含评论作者信息

##### 权限控制规则
- 查看评论列表：认证可选
- 添加评论：需要认证
- 删除评论：需要认证且只能删除自己的评论

---

#### 模块四：点赞模块

##### 前端对应页面/组件
- `Home.vue`、`Article.vue`：点赞按钮

##### 后端对应组件
- **Controller**：`ArticlesController.java`（点赞相关接口）
- **Service**：`ArticleService.java`、`ArticleServiceImpl.java`
- **Repository**：`FavoriteRepository.java`
- **Entity**：`FavoriteEntity.java`

##### 核心业务逻辑与功能点
1. **点赞文章**
   - 创建用户与文章的关联记录
   - 增加文章点赞数
2. **取消点赞**
   - 删除关联记录
   - 减少文章点赞数
3. **查询点赞状态**
   - 判断当前用户是否已点赞某文章

##### 权限控制规则
- 点赞、取消点赞：需要认证

---

#### 模块五：标签模块

##### 前端对应页面/组件
- `Home.vue`：标签云

##### 后端对应组件
- **Controller**：`TagController.java`
- **Service**：`TagService.java`、`TagServiceImpl.java`
- **Repository**：`TagRepository.java`
- **Entity**：`ArticleTagRelationEntity.java`
- **DTO**：`TagDto.java`

##### 核心业务逻辑与功能点
1. **获取热门标签**
   - 查询所有标签并去重
   - 返回标签列表

##### 权限控制规则
- 获取标签列表：无需认证

---

#### 模块六：个人资料模块

##### 前端对应页面/组件
- `Profile.vue`：个人资料页

##### 后端对应组件
- **Controller**：`ProfilesController.java`
- **Service**：`ProfileService.java`、`ProfileServiceImpl.java`
- **Repository**：`FollowRepository.java`
- **Entity**：`FollowEntity.java`
- **DTO**：`ProfileDto.java`

##### 核心业务逻辑与功能点
1. **查看用户资料**
   - 获取用户基本信息
   - 判断当前用户是否关注该用户
2. **关注用户**
   - 创建关注者与被关注者的关联记录
3. **取消关注**
   - 删除关联记录

##### 权限控制规则
- 查看用户资料：认证可选
- 关注、取消关注：需要认证

---

## 五、前后端交互设计

### 5.1 交互协议与规范
- **协议**：RESTful API
- **数据格式**：JSON
- **字符编码**：UTF-8
- **CORS**：已配置跨域支持

### 5.2 认证鉴权方式

#### JWT Token 传递规则
- **位置**：HTTP 请求头 `Authorization`
- **格式**：`Token {jwt_token}`
- **示例**：
  ```http
  Authorization: Token eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
  ```

#### Token 存储方式
- 前端：localStorage
- 键名：`token`

#### 过期处理机制
- Token 有效期：3,000,000 ms（约 50 分钟）
- 过期后请求返回 401 状态码
- 前端应跳转至登录页面

### 5.3 全局统一响应格式规范

#### 成功响应
- 用户相关：`{ "user": { ... } }`
- 文章相关：`{ "article": { ... } }` 或 `{ "articles": [...], "articlesCount": N }`
- 评论相关：`{ "comment": { ... } }` 或 `{ "comments": [...] }`
- 个人资料：`{ "profile": { ... } }`
- 标签：`{ "tags": [...] }`

#### 错误响应示例
```json
{
  "errors": {
    "username": ["has already been taken"],
    "email": ["can't be blank"]
  }
}
```

### 5.4 全局异常处理机制

- **处理类**：`AppExceptionHandler.java`
- **自定义异常**：`AppException.java`
- **错误消息**：`ErrorMessages.java`
- **HTTP 状态码**：
  - 401：未认证
  - 403：无权限
  - 404：资源不存在
  - 409：资源冲突
  - 422：验证错误

### 5.5 核心接口完整清单

#### 用户认证接口

| 接口地址 | 请求方式 | 接口用途 | 请求参数 | 响应格式 | 认证要求 |
|---------|---------|---------|---------|---------|---------|
| `/users` | POST | 用户注册 | `{ "user": { "username", "email", "password" } }` | `{ "user": { ..., "token" } }` | 否 |
| `/users/login` | POST | 用户登录 | `{ "user": { "email", "password" } }` | `{ "user": { ..., "token" } }` | 否 |
| `/user` | GET | 获取当前用户 | - | `{ "user": { ... } }` | 是 |
| `/user` | PUT | 更新当前用户 | `{ "user": { "email"?, "password"?, "username"?, "bio"?, "image"? } }` | `{ "user": { ... } }` | 是 |

#### 个人资料接口

| 接口地址 | 请求方式 | 接口用途 | 请求参数 | 响应格式 | 认证要求 |
|---------|---------|---------|---------|---------|---------|
| `/profiles/{username}` | GET | 获取用户资料 | - | `{ "profile": { ... } }` | 可选 |
| `/profiles/{username}/follow` | POST | 关注用户 | - | `{ "profile": { ... } }` | 是 |
| `/profiles/{username}/follow` | DELETE | 取消关注 | - | `{ "profile": { ... } }` | 是 |

#### 文章接口

| 接口地址 | 请求方式 | 接口用途 | 请求参数 | 响应格式 | 认证要求 |
|---------|---------|---------|---------|---------|---------|
| `/articles` | GET | 获取文章列表 | `?tag=xxx&author=xxx&favorited=xxx&offset=0&limit=20` | `{ "articles": [...], "articlesCount": N }` | 可选 |
| `/articles/feed` | GET | 获取 Feed 流 | `?offset=0&limit=20` | `{ "articles": [...], "articlesCount": N }` | 是 |
| `/articles` | POST | 发布文章 | `{ "article": { "title", "description", "body", "tagList"? } }` | `{ "article": { ... } }` | 是 |
| `/articles/{slug}` | GET | 获取文章详情 | - | `{ "article": { ... } }` | 可选 |
| `/articles/{slug}` | PUT | 更新文章 | `{ "article": { "title"?, "description"?, "body"?, "tagList"? } }` | `{ "article": { ... } }` | 是 |
| `/articles/{slug}` | DELETE | 删除文章 | - | 204 No Content | 是 |
| `/articles/{slug}/favorite` | POST | 点赞文章 | - | `{ "article": { ... } }` | 是 |
| `/articles/{slug}/favorite` | DELETE | 取消点赞 | - | `{ "article": { ... } }` | 是 |

#### 评论接口

| 接口地址 | 请求方式 | 接口用途 | 请求参数 | 响应格式 | 认证要求 |
|---------|---------|---------|---------|---------|---------|
| `/articles/{slug}/comments` | GET | 获取评论列表 | - | `{ "comments": [...] }` | 可选 |
| `/articles/{slug}/comments` | POST | 添加评论 | `{ "comment": { "body" } }` | `{ "comment": { ... } }` | 是 |
| `/articles/{slug}/comments/{id}` | DELETE | 删除评论 | - | 204 No Content | 是 |

#### 标签接口

| 接口地址 | 请求方式 | 接口用途 | 请求参数 | 响应格式 | 认证要求 |
|---------|---------|---------|---------|---------|---------|
| `/tags` | GET | 获取标签列表 | - | `{ "tags": [...] }` | 否 |

---

## 六、数据库设计

### 6.1 数据库表完整清单

| 表名 | 用途 |
|-----|------|
| `users` | 用户信息 |
| `articles` | 文章信息 |
| `comments` | 文章评论 |
| `favorites` | 文章点赞记录 |
| `follows` | 用户关注记录 |
| `tags` | 文章标签关联 |

### 6.2 各表详细结构

#### 表：users（用户表）

| 字段名 | 数据类型 | 约束 | 说明 |
|-------|---------|------|------|
| `id` | BIGINT | PK, AUTO_INCREMENT | 主键 |
| `username` | VARCHAR | NOT NULL, UNIQUE | 用户名 |
| `email` | VARCHAR | NOT NULL, UNIQUE | 邮箱 |
| `password` | VARCHAR | NOT NULL | 加密密码 |
| `bio` | TEXT | NULLABLE | 个人简介 |
| `image` | VARCHAR | NULLABLE | 头像 URL |
| `created_at` | DATETIME | NOT NULL | 创建时间 |
| `updated_at` | DATETIME | NOT NULL | 更新时间 |

#### 表：articles（文章表）

| 字段名 | 数据类型 | 约束 | 说明 |
|-------|---------|------|------|
| `id` | BIGINT | PK, AUTO_INCREMENT | 主键 |
| `slug` | VARCHAR | NOT NULL | URL 友好标识 |
| `title` | VARCHAR | NOT NULL | 标题 |
| `description` | VARCHAR | NOT NULL | 描述 |
| `body` | TEXT | NOT NULL | 正文 |
| `author_id` | BIGINT | FK, NOT NULL | 作者 ID（关联 users） |
| `created_at` | DATETIME | NOT NULL | 创建时间 |
| `updated_at` | DATETIME | NOT NULL | 更新时间 |

#### 表：comments（评论表）

| 字段名 | 数据类型 | 约束 | 说明 |
|-------|---------|------|------|
| `id` | BIGINT | PK, AUTO_INCREMENT | 主键 |
| `body` | TEXT | NOT NULL | 评论内容 |
| `author_id` | BIGINT | FK, NOT NULL | 作者 ID（关联 users） |
| `article_id` | BIGINT | FK, NOT NULL | 文章 ID（关联 articles） |
| `created_at` | DATETIME | NOT NULL | 创建时间 |
| `updated_at` | DATETIME | NOT NULL | 更新时间 |

#### 表：favorites（点赞表）

| 字段名 | 数据类型 | 约束 | 说明 |
|-------|---------|------|------|
| `id` | BIGINT | PK, AUTO_INCREMENT | 主键 |
| `user_id` | BIGINT | FK, NOT NULL | 用户 ID（关联 users） |
| `article_id` | BIGINT | FK, NOT NULL | 文章 ID（关联 articles） |
| `created_at` | DATETIME | NOT NULL | 创建时间 |
| `updated_at` | DATETIME | NOT NULL | 更新时间 |

#### 表：follows（关注表）

| 字段名 | 数据类型 | 约束 | 说明 |
|-------|---------|------|------|
| `id` | BIGINT | PK, AUTO_INCREMENT | 主键 |
| `follower` | BIGINT | FK, NOT NULL | 关注者 ID（关联 users） |
| `followee` | BIGINT | FK, NOT NULL | 被关注者 ID（关联 users） |
| `created_at` | DATETIME | NOT NULL | 创建时间 |
| `updated_at` | DATETIME | NOT NULL | 更新时间 |

**唯一约束**：`(follower, followee)` 组合唯一，防止重复关注

#### 表：tags（标签关联表）

| 字段名 | 数据类型 | 约束 | 说明 |
|-------|---------|------|------|
| `id` | BIGINT | PK, AUTO_INCREMENT | 主键 |
| `tag` | VARCHAR | NOT NULL | 标签名称 |
| `article_id` | BIGINT | FK, NOT NULL | 文章 ID（关联 articles） |
| `created_at` | DATETIME | NOT NULL | 创建时间 |
| `updated_at` | DATETIME | NOT NULL | 更新时间 |

### 6.3 表关联关系

```
users (1) ----< (N) articles
users (1) ----< (N) comments
users (1) ----< (N) favorites
users (1) ----< (N) follows (as follower)
users (1) ----< (N) follows (as followee)

articles (1) ----< (N) comments
articles (1) ----< (N) favorites
articles (1) ----< (N) tags
```

### 6.4 索引设计说明
- 所有表主键 `id` 默认索引
- `users` 表：`username`、`email` 唯一索引
- `follows` 表：`(follower, followee)` 复合唯一索引
- `articles` 表：`slug` 字段建议加索引（查询频繁）

---

## 七、项目核心业务全流程

### 7.1 用户注册→登录→鉴权→个人信息修改全流程

```
1. 用户注册
   前端：填写注册表单 → POST /users
   后端：验证唯一性 → 加密密码 → 保存用户 → 生成 JWT → 返回用户信息+Token
   前端：存储 Token 到 localStorage → 跳转首页

2. 用户登录
   前端：填写登录表单 → POST /users/login
   后端：验证邮箱密码 → 生成 JWT → 返回用户信息+Token
   前端：存储 Token 到 localStorage → 跳转首页

3. 鉴权流程（后续请求）
   前端：从 localStorage 取 Token → 添加到 Authorization 头
   后端：JWTAuthFilter 拦截 → 验证 Token → 解析用户信息 → 存入 SecurityContext

4. 个人信息修改
   前端：填写更新表单 → PUT /user
   后端：验证身份 → 更新用户信息 → 重新生成 Token → 返回
   前端：更新 localStorage 中的 Token
```

### 7.2 文章发布→编辑→删除→列表查询→详情查看全流程

```
1. 发布文章
   前端：填写文章表单 → POST /articles
   后端：验证登录 → 生成 Slug → 保存文章 → 关联标签 → 返回文章详情

2. 编辑文章
   前端：加载文章信息 → 修改 → PUT /articles/{slug}
   后端：验证作者身份 → 更新文章 → 重新生成 Slug → 返回

3. 删除文章
   前端：点击删除 → DELETE /articles/{slug}
   后端：验证作者身份 → 删除文章（级联删除评论、点赞、标签） → 返回 204

4. 列表查询
   前端：筛选条件 → GET /articles
   后端：根据条件查询 → 分页 → 返回文章列表+总数

5. 详情查看
   前端：点击文章 → GET /articles/{slug}
   后端：根据 Slug 查询 → 加载关联数据 → 返回文章详情
```

### 7.3 评论添加→删除→列表查询全流程

```
1. 查看评论列表
   前端：进入文章详情 → GET /articles/{slug}/comments
   后端：查询文章评论 → 返回评论列表

2. 添加评论
   前端：填写评论 → POST /articles/{slug}/comments
   后端：验证登录 → 保存评论 → 返回评论详情

3. 删除评论
   前端：点击删除 → DELETE /articles/{slug}/comments/{id}
   后端：验证作者身份 → 删除评论 → 返回 204
```

### 7.4 文章点赞/取消点赞全流程

```
1. 点赞
   前端：点击点赞按钮 → POST /articles/{slug}/favorite
   后端：验证登录 → 创建点赞记录 → 更新点赞数 → 返回文章详情

2. 取消点赞
   前端：再次点击 → DELETE /articles/{slug}/favorite
   后端：验证登录 → 删除点赞记录 → 更新点赞数 → 返回文章详情
```

### 7.5 标签筛选→文章过滤全流程

```
1. 获取标签列表
   前端：进入首页 → GET /tags
   后端：查询所有标签 → 去重 → 返回标签列表

2. 按标签筛选文章
   前端：点击标签 → GET /articles?tag={tag}
   后端：查询带该标签的文章 → 分页 → 返回文章列表
```

---

## 八、适配课程要求的开发阶段拆分建议

### 阶段一：项目环境搭建与基础配置

| 项目 | Git 提交信息 | 提交规范类型 |
|-----|------------|------------|
| 后端 | 初始化 Spring Boot 项目，配置 Gradle 依赖 | feat |
| 后端 | 配置 application.yaml，设置 H2 数据库 | feat |
| 后端 | 配置 JPA，创建 BaseEntity | feat |
| 前端 | 初始化 Vue 3 + Vite + TypeScript 项目 | feat |
| 前端 | 配置路由、Axios 实例 | feat |

### 阶段二：用户认证模块开发

| 项目 | Git 提交信息 | 提交规范类型 |
|-----|------------|------------|
| 后端 | 创建 UserEntity、UserRepository | feat |
| 后端 | 配置 Spring Security + JWT 工具类 | feat |
| 后端 | 实现用户注册、登录 Service | feat |
| 后端 | 实现 UsersController、UserController | feat |
| 前端 | 创建登录、注册页面 | feat |
| 前端 | 实现用户 API 调用 | feat |
| 前端 | 实现登录状态管理 | feat |

### 阶段三：文章模块开发

| 项目 | Git 提交信息 | 提交规范类型 |
|-----|------------|------------|
| 后端 | 创建 ArticleEntity、ArticleRepository | feat |
| 后端 | 创建 ArticleDto、ArticleQueryParam、FeedParams | feat |
| 后端 | 实现文章 CRUD Service | feat |
| 后端 | 实现 ArticlesController | feat |
| 前端 | 创建首页、文章详情页 | feat |
| 前端 | 创建文章编辑页 | feat |
| 前端 | 实现文章 API 调用 | feat |

### 阶段四：标签模块开发

| 项目 | Git 提交信息 | 提交规范类型 |
|-----|------------|------------|
| 后端 | 创建 ArticleTagRelationEntity、TagRepository | feat |
| 后端 | 实现 TagService、TagController | feat |
| 前端 | 实现标签 API 调用 | feat |
| 前端 | 首页添加标签云组件 | feat |

### 阶段五：评论模块开发

| 项目 | Git 提交信息 | 提交规范类型 |
|-----|------------|------------|
| 后端 | 创建 CommentEntity、CommentRepository | feat |
| 后端 | 实现 CommentService | feat |
| 后端 | ArticlesController 添加评论接口 | feat |
| 前端 | 文章详情页添加评论功能 | feat |

### 阶段六：点赞模块开发

| 项目 | Git 提交信息 | 提交规范类型 |
|-----|------------|------------|
| 后端 | 创建 FavoriteEntity、FavoriteRepository | feat |
| 后端 | ArticleService 添加点赞功能 | feat |
| 后端 | ArticlesController 添加点赞接口 | feat |
| 前端 | 添加点赞按钮组件 | feat |

### 阶段七：个人资料与关注模块开发

| 项目 | Git 提交信息 | 提交规范类型 |
|-----|------------|------------|
| 后端 | 创建 FollowEntity、FollowRepository | feat |
| 后端 | 创建 ProfileDto、ProfileService | feat |
| 后端 | 实现 ProfilesController | feat |
| 前端 | 创建个人资料页 | feat |
| 前端 | 实现关注/取消关注功能 | feat |
| 前端 | 创建设置页 | feat |

### 阶段八：异常处理与优化

| 项目 | Git 提交信息 | 提交规范类型 |
|-----|------------|------------|
| 后端 | 创建 AppException、AppExceptionHandler | refactor |
| 后端 | 完善错误信息与状态码 | refactor |
| 后端 | 添加 CORS 配置 | feat |
| 前端 | 添加全局错误处理 | refactor |
| 前端 | 完善 UI 样式 | refactor |

### 阶段九：测试与联调

| 项目 | Git 提交信息 | 提交规范类型 |
|-----|------------|------------|
| 后端 | 编写单元测试 | test |
| 后端 | 编写集成测试 | test |
| 前端 | 前后端联调，修复 bug | fix |
| 前后端 | 完善文档 | docs |

---

## 九、AI 辅助开发适配说明

### 9.1 失败案例一：JWT Token 验证逻辑错误

#### 对应业务模块
- 用户认证模块

#### AI 可能出现的错误输出类型
- 错误地在 JWT Token 中包含密码等敏感信息
- Token 过期时间设置不合理（过长或过短）
- 签名密钥硬编码且安全性不足
- 未正确处理 Token 过期或验证失败的情况

#### 失败原因分析
1. AI 可能不了解 RealWorld 规范中 Token 的标准格式
2. AI 可能忽视安全最佳实践，在 Token 中存储过多信息
3. AI 可能不会考虑生产环境的密钥管理方案

#### 可复现的 Prompt 设计方向
```
请帮我实现 RealWorld 项目的 JWT Token 生成与验证功能，需要符合以下要求：
1. 只在 Token 中存储用户 ID，不包含密码等敏感信息
2. Token 格式符合 RealWorld 规范：Authorization: Token {token}
3. 使用 HS256 签名算法
4. 请参考项目中已有的 JwtUtils.java 实现方式
```

---

### 9.2 失败案例二：文章 Slug 生成逻辑错误

#### 对应业务模块
- 文章模块

#### AI 可能出现的错误输出类型
- 未处理中文、特殊字符，导致 Slug 包含非法字符
- 未处理标题重复的情况，导致 Slug 冲突
- Slug 过长，不符合 URL 规范
- 更新文章时未重新生成 Slug

#### 失败原因分析
1. AI 可能不了解 Slug 在 URL 中的特殊要求
2. AI 可能忽视了标题重复的边界情况
3. AI 可能没有考虑国际化场景（中文标题）

#### 可复现的 Prompt 设计方向
```
请帮我实现文章 Slug 生成功能，要求：
1. 将标题转换为 URL 友好格式，只包含字母、数字、连字符
2. 处理中文标题（可使用拼音或其他方式）
3. 如果 Slug 已存在，添加递增数字后缀（如：my-article-2）
4. 请参考项目 ArticleServiceImpl.java 中的现有实现
```

---

### 9.3 失败案例三：数据库关联查询 N+1 问题

#### 对应业务模块
- 文章模块、评论模块

#### AI 可能出现的错误输出类型
- 查询文章列表时，逐篇查询作者信息，导致 N+1 查询问题
- 未使用 JPA 的 @EntityGraph 或 JOIN FETCH
- 未考虑懒加载导致的 Session 关闭问题

#### 失败原因分析
1. AI 可能不了解 JPA 懒加载的机制
2. AI 可能不了解 @EntityGraph 等优化注解的使用
3. AI 可能忽视数据库查询性能问题

#### 可复现的 Prompt 设计方向
```
请帮我优化文章列表查询功能，要求：
1. 使用 JPA @EntityGraph 一次性加载作者和标签信息
2. 避免 N+1 查询问题
3. 请参考项目 ArticleEntity.java 中的 @NamedEntityGraph 注解
4. 参考 ArticleRepository.java 的现有实现
```

---

### 9.4 通用 AI 开发提示建议

1. **先看现有代码**：让 AI 先阅读项目中已有的代码，保持风格一致
2. **明确规范**：强调 RealWorld 官方 API 规范的重要性
3. **提示边界情况**：明确告知 AI 需要处理的异常情况和边界条件
4. **强调安全**：提醒 AI 注意安全最佳实践（密码加密、JWT 安全等）
5. **性能考量**：提醒 AI 注意数据库查询优化、避免 N+1 问题

---

## 十、总结

本 RealWorld 项目是一个典型的前后端分离社交博客应用，采用 Spring Boot + Vue 3 技术栈，完整实现了 RealWorld 官方规范的所有功能。项目结构清晰，模块划分合理，适合作为课程项目学习和开发参考。

文档编写日期：2026-04-28
