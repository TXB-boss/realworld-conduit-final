# 🚀 RealWorld项目快速启动指南

## 后端启动（最简单方式）

### 使用IntelliJ IDEA

1. 打开IntelliJ IDEA
2. 选择 `File` → `Open`
3. 选择文件夹：`backend`
4. 等待项目导入完成（右下角进度条）
5. 找到文件：`src/main/java/io/zoooohs/realworld/RealWorldApplication.java`
6. 右键点击该文件
7. 选择 `Run 'RealWorldApplication'`

### 使用Eclipse

1. 打开Eclipse
2. 选择 `File` → `Import` → `Existing Gradle Project`
3. 选择项目根目录
4. 点击Finish等待导入
5. 找到主类并右键Run

### 验证启动成功

看到类似日志表示成功：
```
Started RealWorldApplication in X.XXX seconds
```

---

## 📱 测试API

### 用户注册

在Postman中：
- **方法**: POST
- **URL**: http://localhost:8082/api/users
- **Body** (JSON):
```json
{
  "user": {
    "username": "testuser",
    "email": "test@example.com",
    "password": "password123"
  }
}
```

### 截图保存

将成功响应截图保存到：
`docs/screenshots/03_用户注册.png`

---

## 🛠️ Gradle Wrapper问题

如果需要恢复gradle-wrapper.jar：
1. 从一个新的Spring Boot项目中复制
2. 或者使用IDE内置的Gradle支持直接运行
