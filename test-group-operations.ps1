# 그룹 관련 기능 테스트 스크립트
# 먼저 서버가 실행 중인지 확인하고, 다음 순서로 테스트합니다:
# 1. 사용자 등록/로그인
# 2. 그룹 생성
# 3. 그룹 목록 조회
# 4. 그룹에 멤버 추가
# 5. 그룹 멤버 목록 조회
# 6. 그룹에서 멤버 삭제
# 7. 그룹 삭제

$baseUrl = "http://localhost:8080"

Write-Host "=== 그룹 기능 테스트 시작 ===" -ForegroundColor Green

# 1. 사용자 등록
Write-Host "`n1. 사용자 등록 테스트" -ForegroundColor Yellow
$registerData1 = @{
    username = "testuser1"
    password = "password123"
} | ConvertTo-Json

$registerData2 = @{
    username = "testuser2"
    password = "password123"
} | ConvertTo-Json

try {
    $response1 = Invoke-RestMethod -Uri "$baseUrl/api/auth/register" -Method POST -Body $registerData1 -ContentType "application/json"
    Write-Host "사용자1 등록 성공: $($response1)" -ForegroundColor Green
} catch {
    Write-Host "사용자1 등록 실패 (이미 존재할 수 있음): $($_.Exception.Message)" -ForegroundColor Yellow
}

try {
    $response2 = Invoke-RestMethod -Uri "$baseUrl/api/auth/register" -Method POST -Body $registerData2 -ContentType "application/json"
    Write-Host "사용자2 등록 성공: $($response2)" -ForegroundColor Green
} catch {
    Write-Host "사용자2 등록 실패 (이미 존재할 수 있음): $($_.Exception.Message)" -ForegroundColor Yellow
}

# 2. 로그인하여 토큰 획득
Write-Host "`n2. 로그인 테스트" -ForegroundColor Yellow
$loginData = @{
    username = "testuser1"
    password = "password123"
} | ConvertTo-Json

try {
    $loginResponse = Invoke-RestMethod -Uri "$baseUrl/api/auth/login" -Method POST -Body $loginData -ContentType "application/json"
    $token = $loginResponse.token
    Write-Host "로그인 성공, 토큰 획득" -ForegroundColor Green
} catch {
    Write-Host "로그인 실패: $($_.Exception.Message)" -ForegroundColor Red
    exit
}

# 3. 그룹 생성
Write-Host "`n3. 그룹 생성 테스트" -ForegroundColor Yellow
$groupData = @{
    name = "테스트 그룹"
} | ConvertTo-Json

try {
    $headers = @{
        "Authorization" = "Bearer $token"
        "Content-Type" = "application/json"
    }
    
    $createGroupResponse = Invoke-RestMethod -Uri "$baseUrl/api/groups" -Method POST -Body $groupData -Headers $headers
    Write-Host "그룹 생성 성공: $($createGroupResponse)" -ForegroundColor Green
} catch {
    Write-Host "그룹 생성 실패: $($_.Exception.Message)" -ForegroundColor Red
    exit
}

# 4. 그룹 목록 조회
Write-Host "`n4. 그룹 목록 조회 테스트" -ForegroundColor Yellow
try {
    $groupsResponse = Invoke-RestMethod -Uri "$baseUrl/api/groups" -Method GET -Headers $headers
    Write-Host "그룹 목록 조회 성공:" -ForegroundColor Green
    $groupsResponse | ConvertTo-Json -Depth 3
} catch {
    Write-Host "그룹 목록 조회 실패: $($_.Exception.Message)" -ForegroundColor Red
}

# 그룹 ID 추출 (첫 번째 그룹 사용)
$groupId = $groupsResponse[0].id
Write-Host "사용할 그룹 ID: $groupId" -ForegroundColor Cyan

# 5. 그룹에 멤버 추가
Write-Host "`n5. 그룹에 멤버 추가 테스트" -ForegroundColor Yellow
$addMemberData = @{
    memberUsername = "testuser2"
} | ConvertTo-Json

try {
    $addMemberResponse = Invoke-RestMethod -Uri "$baseUrl/api/groups/$groupId/members" -Method POST -Body $addMemberData -Headers $headers
    Write-Host "멤버 추가 성공: $($addMemberResponse)" -ForegroundColor Green
} catch {
    Write-Host "멤버 추가 실패: $($_.Exception.Message)" -ForegroundColor Red
}

# 6. 그룹 멤버 목록 조회
Write-Host "`n6. 그룹 멤버 목록 조회 테스트" -ForegroundColor Yellow
try {
    $membersResponse = Invoke-RestMethod -Uri "$baseUrl/api/groups/$groupId/members" -Method GET -Headers $headers
    Write-Host "멤버 목록 조회 성공:" -ForegroundColor Green
    $membersResponse | ConvertTo-Json -Depth 3
} catch {
    Write-Host "멤버 목록 조회 실패: $($_.Exception.Message)" -ForegroundColor Red
}

# 7. 그룹에서 멤버 삭제
Write-Host "`n7. 그룹에서 멤버 삭제 테스트" -ForegroundColor Yellow
try {
    # testuser2의 ID를 찾기 위해 사용자 정보 조회
    $userResponse = Invoke-RestMethod -Uri "$baseUrl/api/auth/users/testuser2" -Method GET -Headers $headers
    $memberId = $userResponse.id
    
    $removeMemberResponse = Invoke-RestMethod -Uri "$baseUrl/api/groups/$groupId/members/$memberId" -Method DELETE -Headers $headers
    Write-Host "멤버 삭제 성공: $($removeMemberResponse)" -ForegroundColor Green
} catch {
    Write-Host "멤버 삭제 실패: $($_.Exception.Message)" -ForegroundColor Red
}

# 8. 그룹 삭제
Write-Host "`n8. 그룹 삭제 테스트" -ForegroundColor Yellow
try {
    $deleteGroupResponse = Invoke-RestMethod -Uri "$baseUrl/api/groups/$groupId" -Method DELETE -Headers $headers
    Write-Host "그룹 삭제 성공: $($deleteGroupResponse)" -ForegroundColor Green
} catch {
    Write-Host "그룹 삭제 실패: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host "`n=== 그룹 기능 테스트 완료 ===" -ForegroundColor Green 