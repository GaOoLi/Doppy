# JWT 친구 및 그룹 관리 시스템 API 명세서

## 📋 개요
- **Base URL**: `http://localhost:8080`
- **인증 방식**: JWT Bearer Token
- **Content-Type**: `application/json`

---

## 🔐 인증 API

### 1. 사용자 등록
```http
POST /api/auth/register
```

**Request Body:**
```json
{
  "username": "string",
  "password": "string"
}
```

**Response:**
```json
{
  "message": "사용자가 성공적으로 등록되었습니다."
}
```

### 2. 사용자 로그인
```http
POST /api/auth/login
```

**Request Body:**
```json
{
  "username": "string",
  "password": "string"
}
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "message": "로그인 성공"
}
```

### 3. 사용자 정보 조회
```http
GET /api/auth/users/{username}
```

**Headers:**
```
Authorization: Bearer {token}
```

**Response:**
```json
{
  "id": 1,
  "username": "testuser1",
  "role": "USER"
}
```

---

## 👥 친구 관리 API

### 1. 친구 신청
```http
POST /api/friends/request
```

**Headers:**
```
Authorization: Bearer {token}
Content-Type: application/json
```

**Request Body:**
```json
{
  "targetUsername": "string"
}
```

**Response:**
```json
{
  "message": "친구 신청이 완료되었습니다."
}
```

### 2. 받은 친구 요청 목록 조회
```http
GET /api/friends/received-requests
```

**Headers:**
```
Authorization: Bearer {token}
```

**Response:**
```json
[
  {
    "id": 1,
    "username": "testuser1",
    "status": "REQUESTED",
    "createdAt": "2025-08-09T12:49:40.221",
    "requester": false
  }
]
```

### 3. 친구 요청 수락
```http
POST /api/friends/accept/{requesterUsername}
```

**Headers:**
```
Authorization: Bearer {token}
```

**Response:**
```json
{
  "message": "친구 요청을 수락했습니다."
}
```

### 4. 친구 요청 거절
```http
POST /api/friends/reject/{requesterUsername}
```

**Headers:**
```
Authorization: Bearer {token}
```

**Response:**
```json
{
  "message": "친구 요청을 거절했습니다."
}
```

### 5. 친구 차단
```http
POST /api/friends/block/{targetUsername}
```

**Headers:**
```
Authorization: Bearer {token}
```

**Response:**
```json
{
  "message": "사용자를 차단했습니다."
}
```

### 6. 수락된 친구 목록 조회
```http
GET /api/friends/accepted
```

**Headers:**
```
Authorization: Bearer {token}
```

**Response:**
```json
[
  {
    "id": 1,
    "username": "testuser2",
    "status": "ACCEPTED",
    "createdAt": "2025-08-09T12:49:56.376",
    "requester": true
  }
]
```

### 7. 보낸 친구 요청 목록 조회
```http
GET /api/friends/sent-requests
```

**Headers:**
```
Authorization: Bearer {token}
```

**Response:**
```json
[
  {
    "id": 1,
    "username": "testuser2",
    "status": "REQUESTED",
    "createdAt": "2025-08-09T12:49:40.221",
    "requester": true
  }
]
```

### 8. 사용자 검색 (친구 신청용)
```http
GET /api/friends/search?username={searchTerm}
```

**Headers:**
```
Authorization: Bearer {token}
```

**Response:**
```json
[
  {
    "username": "testuser2"
  }
]
```

---

## 👥 그룹 관리 API

### 1. 그룹 생성
```http
POST /api/groups
```

**Headers:**
```
Authorization: Bearer {token}
Content-Type: application/json
```

**Request Body:**
```json
{
  "name": "string"
}
```

**Response:**
```json
{
  "id": 1,
  "name": "테스트 그룹",
  "owner": {
    "id": 1,
    "username": "testuser1"
  }
}
```

### 2. 그룹 목록 조회
```http
GET /api/groups
```

**Headers:**
```
Authorization: Bearer {token}
```

**Response:**
```json
[
  {
    "id": 1,
    "name": "테스트 그룹",
    "owner": {
      "id": 1,
      "username": "testuser1"
    }
  }
]
```

### 3. 그룹에 멤버 추가
```http
POST /api/groups/{groupId}/members
```

**Headers:**
```
Authorization: Bearer {token}
Content-Type: application/json
```

**Request Body:**
```json
{
  "memberUsername": "string"
}
```

**Response:**
```json
{
  "message": "멤버가 그룹에 추가되었습니다."
}
```

**에러 케이스:**
- 그룹이 존재하지 않는 경우
- 그룹 소유자가 아닌 경우
- 이미 그룹 멤버인 경우
- **친구 관계가 아닌 경우** (핵심 기능)

### 4. 그룹 멤버 목록 조회
```http
GET /api/groups/{groupId}/members
```

**Headers:**
```
Authorization: Bearer {token}
```

**Response:**
```json
[
  {
    "id": 1,
    "member": {
      "id": 2,
      "username": "testuser2"
    },
    "group": {
      "id": 1,
      "name": "테스트 그룹"
    }
  }
]
```

### 5. 그룹에서 멤버 삭제
```http
DELETE /api/groups/{groupId}/members/{memberId}
```

**Headers:**
```
Authorization: Bearer {token}
```

**Response:**
```json
{
  "message": "멤버가 그룹에서 삭제되었습니다."
}
```

### 6. 그룹 삭제
```http
DELETE /api/groups/{groupId}
```

**Headers:**
```
Authorization: Bearer {token}
```

**Response:**
```json
{
  "message": "그룹이 삭제되었습니다."
}
```

---

## 📝 게시물 관리 API

### 1. 게시물 생성
```http
POST /api/posts
```

**Headers:**
```
Authorization: Bearer {token}
Content-Type: application/json
```

**Request Body:**
```json
{
  "title": "string",
  "content": "string",
  "visibility": "PUBLIC|FRIENDS|GROUP_ONLY|PRIVATE"
}
```

**Response:**
```json
{
  "id": 1,
  "title": "게시물 제목",
  "content": "게시물 내용",
  "visibility": "PUBLIC",
  "author": {
    "id": 1,
    "username": "testuser1"
  },
  "createdAt": "2025-08-09T12:00:00"
}
```

### 2. 게시물 목록 조회
```http
GET /api/posts
```

**Headers:**
```
Authorization: Bearer {token}
```

**Response:**
```json
[
  {
    "id": 1,
    "title": "게시물 제목",
    "content": "게시물 내용",
    "visibility": "PUBLIC",
    "author": {
      "id": 1,
      "username": "testuser1"
    },
    "createdAt": "2025-08-09T12:00:00"
  }
]
```

---

## 🔒 보안 및 권한

### 인증
- 모든 API (로그인, 등록 제외)는 JWT 토큰이 필요합니다.
- 토큰은 `Authorization: Bearer {token}` 헤더로 전송됩니다.

### 권한 검증
- **그룹 관리**: 그룹 소유자만 멤버 추가/삭제 가능
- **친구 관계**: 친구 관계가 설정된 사용자만 그룹에 초대 가능
- **게시물**: 작성자만 수정/삭제 가능

---

## 📊 상태 코드

| 코드 | 설명 |
|------|------|
| 200 | 성공 |
| 201 | 생성 성공 |
| 400 | 잘못된 요청 |
| 401 | 인증 실패 |
| 403 | 권한 없음 |
| 404 | 리소스 없음 |
| 409 | 충돌 (이미 존재하는 관계 등) |

---

## 🚀 핵심 기능

### 1. 친구 관계 기반 그룹 초대
- ✅ 친구 신청 → 수락 → 그룹 초대 가능
- ❌ 친구 관계 없이 그룹 초대 시도 시 실패

### 2. 그룹 관리
- ✅ 그룹 생성, 멤버 추가/삭제, 그룹 삭제
- ✅ 그룹 소유자 권한 검증

### 3. 보안
- ✅ JWT 토큰 기반 인증
- ✅ 권한 기반 접근 제어

---

## 📝 사용 예시

### 전체 플로우 테스트
1. 사용자 등록 (testuser1, testuser2)
2. 로그인하여 토큰 획득
3. testuser1이 testuser2에게 친구 신청
4. testuser2가 친구 요청 수락
5. testuser1이 그룹 생성
6. testuser1이 testuser2를 그룹에 초대 (성공)
7. 친구가 아닌 사용자 초대 시도 (실패)

이 API 명세서를 통해 모든 기능을 테스트하고 활용할 수 있습니다. 