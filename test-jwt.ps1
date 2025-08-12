# JWT Spring Security 테스트 스크립트 (PowerShell)
Write-Host "=== JWT Spring Security Test Start ===" -ForegroundColor Green

# 서버가 시작될 때까지 대기
Write-Host "Waiting for server to start..." -ForegroundColor Yellow
Start-Sleep -Seconds 10

# 1. 공개 API 테스트 (인증 불필요)
Write-Host "`n1. 공개 API 테스트 (인증 불필요)" -ForegroundColor Cyan
try {
    $response = Invoke-RestMethod -Uri "http://localhost:8080/api/public/hello" -Method GET
    Write-Host "응답: $response" -ForegroundColor Green
} catch {
    Write-Host "오류: $($_.Exception.Message)" -ForegroundColor Red
}

# 2. 인증 필요 API 테스트 (토큰 없이 - 실패 예상)
Write-Host "`n2. 인증 필요 API 테스트 (토큰 없이 - 실패 예상)" -ForegroundColor Cyan
try {
    $response = Invoke-RestMethod -Uri "http://localhost:8080/api/private/hello" -Method GET
    Write-Host "응답: $response" -ForegroundColor Green
} catch {
    Write-Host "예상된 오류 (인증 필요): $($_.Exception.Message)" -ForegroundColor Yellow
}

# 3. 사용자 등록
Write-Host "`n3. 사용자 등록" -ForegroundColor Cyan
try {
    $response = Invoke-RestMethod -Uri "http://localhost:8080/api/auth/register?username=testuser&password=testpass&role=USER" -Method POST
    Write-Host "사용자 등록 성공: $($response | ConvertTo-Json)" -ForegroundColor Green
} catch {
    Write-Host "사용자 등록 오류: $($_.Exception.Message)" -ForegroundColor Red
}

# 4. 로그인하여 JWT 토큰 획득
Write-Host "`n4. 로그인하여 JWT 토큰 획득" -ForegroundColor Cyan
try {
    $loginBody = @{
        username = "testuser"
        password = "testpass"
    } | ConvertTo-Json

    $loginResponse = Invoke-RestMethod -Uri "http://localhost:8080/api/auth/login" -Method POST -Body $loginBody -ContentType "application/json"
    Write-Host "로그인 성공: $($loginResponse | ConvertTo-Json)" -ForegroundColor Green
    
    $token = $loginResponse.token
    Write-Host "추출된 토큰: $token" -ForegroundColor Yellow
} catch {
    Write-Host "로그인 오류: $($_.Exception.Message)" -ForegroundColor Red
    $token = $null
}

# 5. 인증 필요 API 테스트 (토큰과 함께 - 성공 예상)
if ($token) {
    Write-Host "`n5. 인증 필요 API 테스트 (토큰과 함께 - 성공 예상)" -ForegroundColor Cyan
    try {
        $headers = @{
            "Authorization" = "Bearer $token"
        }
        $response = Invoke-RestMethod -Uri "http://localhost:8080/api/private/hello" -Method GET -Headers $headers
        Write-Host "응답: $response" -ForegroundColor Green
    } catch {
        Write-Host "오류: $($_.Exception.Message)" -ForegroundColor Red
    }

    # 6. 관리자 API 테스트
    Write-Host "`n6. 관리자 API 테스트" -ForegroundColor Cyan
    try {
        $response = Invoke-RestMethod -Uri "http://localhost:8080/api/admin/hello" -Method GET -Headers $headers
        Write-Host "응답: $response" -ForegroundColor Green
    } catch {
        Write-Host "오류: $($_.Exception.Message)" -ForegroundColor Red
    }
}

# 7. 잘못된 토큰으로 테스트 (실패 예상)
Write-Host "`n7. 잘못된 토큰으로 테스트 (실패 예상)" -ForegroundColor Cyan
try {
    $invalidHeaders = @{
        "Authorization" = "Bearer invalid_token_here"
    }
    $response = Invoke-RestMethod -Uri "http://localhost:8080/api/private/hello" -Method GET -Headers $invalidHeaders
    Write-Host "응답: $response" -ForegroundColor Green
} catch {
    Write-Host "예상된 오류 (잘못된 토큰): $($_.Exception.Message)" -ForegroundColor Yellow
}

Write-Host "`n=== Test Complete ===" -ForegroundColor Green 