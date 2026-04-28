# 项目架构文档

---

## RealWorld项目架构

本项目为前后端分离的RealWorld社交博客应用。

### 技术栈

- **后端**: Spring Boot 2.6.7 + Gradle 7.4.1 + Spring Data JPA + Spring Security + H2 Database
- **前端**: Vue 3.5.25 + Vite 7.3.1 + TypeScript + Vue Router 4 + Axios

### 项目结构

```
realworld-conduit-final/
├── backend/          # Spring Boot后端项目
├── frontend/         # Vue 3前端项目
├── docs/             # 项目文档
│   ├── ai-usage.md  # AI使用记录
│   ├── architecture.md
│   └── screenshots/
├── openapi.yml      # RealWorld官方API规范
├── project-analysis.md
└── ...
```

更多详细内容请参考project-analysis.md和openapi.yml。

