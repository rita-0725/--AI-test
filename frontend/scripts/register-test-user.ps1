$body = @{
    username = "test_apply_user"
    password = "123456"
    role = "PERSONAL"
    realName = "测试用户"
    phone = "13800138000"
    email = "test@example.com"
} | ConvertTo-Json

try {
    $response = Invoke-RestMethod -Uri "http://localhost:8080/api/auth/register" -Method Post -Body $body -ContentType "application/json"
    Write-Host "注册成功: $response"
} catch {
    Write-Host "注册失败: $($_.Exception.Message)"
}