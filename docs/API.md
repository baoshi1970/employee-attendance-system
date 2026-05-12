# Employee Attendance System - API Documentation

## Base URL
```
http://localhost:8080
```

## Authentication
All API endpoints (except auth endpoints) require JWT authentication:
```
Authorization: Bearer <access_token>
```

## Authentication Endpoints

### User Registration
```http
POST /api/auth/register
Content-Type: application/json

{
  "email": "user@example.com",
  "password": "password123",
  "name": "John Doe",
  "employeeId": "EMP001",
  "departmentId": "uuid",
  "roleId": "uuid"
}
```

### User Login
```http
POST /api/auth/login
Content-Type: application/json

{
  "email": "user@example.com",
  "password": "password123"
}
```

**Response:**
```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "tokenType": "Bearer",
  "expiresIn": 28800,
  "user": {
    "id": "uuid",
    "employeeId": "EMP001",
    "email": "user@example.com",
    "name": "John Doe",
    "department": "IT",
    "role": "EMPLOYEE"
  }
}
```

### Refresh Token
```http
POST /api/auth/refresh
Content-Type: application/json

{
  "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
}
```

### Get Current User
```http
GET /api/auth/me
Authorization: Bearer <access_token>
```

## Attendance Endpoints

### Check In
```http
POST /api/attendance/check-in
Authorization: Bearer <access_token>
Content-Type: application/json

{
  "qrCodeData": "ATT-uuid-timestamp"
}
```

**Response:**
```json
{
  "id": 1,
  "checkInTime": "2024-01-15T09:00:00",
  "date": "2024-01-15",
  "status": "PRESENT",
  "workHours": 0.00,
  "user": {
    "id": "uuid",
    "name": "John Doe",
    "employeeId": "EMP001"
  }
}
```

### Check Out
```http
POST /api/attendance/check-out
Authorization: Bearer <access_token>
```

**Response:**
```json
{
  "id": 1,
  "checkInTime": "2024-01-15T09:00:00",
  "checkOutTime": "2024-01-15T17:30:00",
  "date": "2024-01-15",
  "status": "PRESENT",
  "workHours": 8.50
}
```

### Get My Attendance Records
```http
GET /api/attendance/my-records?page=0&size=20&sort=date,desc
Authorization: Bearer <access_token>
```

**Response:**
```json
{
  "content": [
    {
      "id": 1,
      "date": "2024-01-15",
      "checkInTime": "2024-01-15T09:00:00",
      "checkOutTime": "2024-01-15T17:30:00",
      "status": "PRESENT",
      "workHours": 8.50
    }
  ],
  "pageable": {
    "pageNumber": 0,
    "pageSize": 20
  },
  "totalPages": 5,
  "totalElements": 100
}
```

### Get Attendance Statistics
```http
GET /api/attendance/statistics
Authorization: Bearer <access_token>
```

**Response:**
```json
{
  "totalDays": 20,
  "presentDays": 18,
  "lateDays": 1,
  "absentDays": 1,
  "averageWorkHours": 8.2,
  "thisWeek": {
    "present": 4,
    "late": 1,
    "absent": 0
  },
  "thisMonth": {
    "present": 18,
    "late": 1,
    "absent": 1
  }
}
```

## Leave Management Endpoints

### Request Leave
```http
POST /api/leave/request
Authorization: Bearer <access_token>
Content-Type: application/json

{
  "leaveType": "ANNUAL",
  "startDate": "2024-02-01",
  "endDate": "2024-02-05",
  "days": 5,
  "reason": "Family vacation"
}
```

**Response:**
```json
{
  "id": 1,
  "leaveType": "ANNUAL",
  "startDate": "2024-02-01",
  "endDate": "2024-02-05",
  "days": 5,
  "status": "PENDING",
  "reason": "Family vacation",
  "createdAt": "2024-01-15T10:00:00"
}
```

### Get My Leave Requests
```http
GET /api/leave/my-requests
Authorization: Bearer <access_token>
```

### Get Pending Leave Requests (Manager)
```http
GET /api/leave/pending
Authorization: Bearer <access_token>
```

### Approve Leave Request (Manager)
```http
PUT /api/leave/{id}/approve
Authorization: Bearer <access_token>
```

### Reject Leave Request (Manager)
```http
PUT /api/leave/{id}/reject
Authorization: Bearer <access_token>
Content-Type: application/json

{
  "rejectionReason": "Insufficient staff coverage"
}
```

## Admin Endpoints

### Get All Users
```http
GET /api/admin/users?page=0&size=20&sort=name,asc
Authorization: Bearer <access_token>
```

### Get All Attendance Records
```http
GET /api/admin/attendance?date=2024-01-15&departmentId=uuid
Authorization: Bearer <access_token>
```

### Generate Attendance Reports
```http
GET /api/admin/reports?type=monthly&startDate=2024-01-01&endDate=2024-01-31
Authorization: Bearer <access_token>
```

### Generate QR Codes
```http
POST /api/admin/qr/generate
Authorization: Bearer <access_token>
Content-Type: application/json

{
  "userId": "uuid",
  "count": 5
}
```

## Error Responses

All endpoints may return these error responses:

### 400 Bad Request
```json
{
  "timestamp": "2024-01-15T10:00:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed for field 'email'",
  "path": "/api/auth/register"
}
```

### 401 Unauthorized
```json
{
  "timestamp": "2024-01-15T10:00:00",
  "status": 401,
  "error": "Unauthorized",
  "message": "Invalid or expired token",
  "path": "/api/attendance/my-records"
}
```

### 403 Forbidden
```json
{
  "timestamp": "2024-01-15T10:00:00",
  "status": 403,
  "error": "Forbidden",
  "message": "Access denied",
  "path": "/api/admin/users"
}
```

### 404 Not Found
```json
{
  "timestamp": "2024-01-15T10:00:00",
  "status": 404,
  "error": "Not Found",
  "message": "Resource not found",
  "path": "/api/attendance/records/2024-01-15"
}
```

### 500 Internal Server Error
```json
{
  "timestamp": "2024-01-15T10:00:00",
  "status": 500,
  "error": "Internal Server Error",
  "message": "An unexpected error occurred",
  "path": "/api/attendance/check-in"
}
```

## Rate Limiting

- **Auth endpoints**: 5 requests per second
- **API endpoints**: 10 requests per second

## CORS

The API supports CORS for these origins:
- `http://localhost:3000`
- `http://localhost:5173`

## Pagination

List endpoints support pagination:
```
?page=0&size=20&sort=date,desc
```

- `page`: Page number (default: 0)
- `size`: Items per page (default: 20, max: 100)
- `sort`: Sort field and direction (default: `id,asc`)

## Health Check

```http
GET /actuator/health
```

**Response:**
```json
{
  "status": "UP",
  "components": {
    "db": {
      "status": "UP",
      "details": {
        "database": "PostgreSQL",
        "validationQuery": "isValid()"
      }
    },
    "redis": {
      "status": "UP",
      "details": {
        "version": "7.0"
      }
    }
  }
}
```