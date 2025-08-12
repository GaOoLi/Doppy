#!/bin/bash

# JWT Spring Security 테스트 스크립트
echo "=== JWT Spring Security 테스트 시작 ==="

# 서버가 시작될 때까지 대기
echo "서버 시작 대기 중..."
sleep 10

# 1. 공개 API 테스트 (인증 불필요)
echo ""
echo "1. 공개 API 테스트 (인증 불필요)"
curl -X GET http://localhost:8080/api/public/hello
echo ""

# 2. 인증 필요 API 테스트 (토큰 없이 - 실패 예상)
echo ""
echo "2. 인증 필요 API 테스트 (토큰 없이 - 실패 예상)"
curl -X GET http://localhost:8080/api/private/hello
echo ""

# 3. 사용자 등록
echo ""
echo "3. 사용자 등록"
curl -X POST "http://localhost:8080/api/auth/register?username=testuser&password=testpass&role=USER"
echo ""

# 4. 로그인하여 JWT 토큰 획득
echo ""
echo "4. 로그인하여 JWT 토큰 획득"
LOGIN_RESPONSE=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"testuser","password":"testpass"}')
echo "로그인 응답: $LOGIN_RESPONSE"

# JWT 토큰 추출
TOKEN=$(echo $LOGIN_RESPONSE | grep -o '"token":"[^"]*"' | cut -d'"' -f4)
echo "추출된 토큰: $TOKEN"

# 5. 인증 필요 API 테스트 (토큰과 함께 - 성공 예상)
echo ""
echo "5. 인증 필요 API 테스트 (토큰과 함께 - 성공 예상)"
curl -X GET http://localhost:8080/api/private/hello \
  -H "Authorization: Bearer $TOKEN"
echo ""

# 6. 관리자 API 테스트
echo ""
echo "6. 관리자 API 테스트"
curl -X GET http://localhost:8080/api/admin/hello \
  -H "Authorization: Bearer $TOKEN"
echo ""

# 7. 잘못된 토큰으로 테스트 (실패 예상)
echo ""
echo "7. 잘못된 토큰으로 테스트 (실패 예상)"
curl -X GET http://localhost:8080/api/private/hello \
  -H "Authorization: Bearer invalid_token_here"
echo ""

echo ""
echo "=== 테스트 완료 ===" 