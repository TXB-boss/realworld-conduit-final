# 用户注册接口测试结果

## 测试日期
2026年4月29日

## 测试命令
```powershell
$headers = @{"Content-Type" = "application/json"}
$body = '{"user": {"username": "testuser2", "email": "test2@example.com", "password": "password123"}}'
$response = Invoke-RestMethod -Uri "http://localhost:8082/api/users" -Method Post -Headers $headers -Body $body
```

## 测试响应
```json
{
    "user":  {
                 "email":  "test2@example.com",
                 "token":  "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJ0ZXN0dXNlcjIiLCJpZCI6MiwiaWF0IjoxNzc3NDQxMTQ2LCJleHAiOjE3Nzc0NDQxNDZ9.Jm9Bp-SQJBonguXofb81cW2vZfktknyGLcDMY-qBIog",
                 "username":  "testuser2",
                 "bio":  null,
                 "image":  null
             }
}
```

## 测试结果
✅ 成功！
