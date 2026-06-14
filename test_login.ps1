# 测试登录
$headers = @{
    'Content-Type' = 'application/json'
}
$body = '{"username":"user1","password":"user123"}'
try {
    Write-Host "=== 测试登录接口 ==="
    $response = Invoke-WebRequest -Uri 'http://localhost:8080/api/auth/login' -Method POST -Body $body -Headers $headers
    Write-Host "Status Code: $($response.StatusCode)"
    $responseJson = $response.Content | ConvertFrom-Json
    $token = $responseJson.data.token
    Write-Host "登录成功！Token获取成功"
    
    # 测试个人信息接口
    Write-Host "`n=== 测试个人信息接口 ==="
    $authHeaders = @{
        'Content-Type' = 'application/json'
        'Authorization' = "Bearer $token"
    }
    $profileResponse = Invoke-WebRequest -Uri 'http://localhost:8080/api/personal/profile' -Method GET -Headers $authHeaders
    Write-Host "Status Code: $($profileResponse.StatusCode)"
    Write-Host "Response: $($profileResponse.Content)"
    
    # 测试简历接口
    Write-Host "`n=== 测试简历接口 ==="
    $resumesResponse = Invoke-WebRequest -Uri 'http://localhost:8080/api/personal/resumes' -Method GET -Headers $authHeaders
    Write-Host "Status Code: $($resumesResponse.StatusCode)"
    Write-Host "Response: $($resumesResponse.Content)"
    
} catch {
    Write-Host "Error: $($_.Exception.Message)"
    if ($_.Exception.Response) {
        $reader = New-Object System.IO.StreamReader($_.Exception.Response.GetResponseStream())
        $responseBody = $reader.ReadToEnd()
        Write-Host "Response Body: $responseBody"
    }
}