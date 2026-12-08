# REST API Specification & Reference

This document provides a comprehensive REST API specification for the **Campus Grievance System**. All APIs return responses encapsulated in a standardized `ApiResponse<T>` wrapper.

---

## Standard Response Wrappers

### Success Response Structure (`200 OK`, `201 Created`)
```json
{
  "success": true,
  "message": "Operation completed successfully",
  "data": { ... }
}
```

### Error Response Structure (`400 Bad Request`, `401 Unauthorized`, `403 Forbidden`, `404 Not Found`)
```json
{
  "success": false,
  "message": "Detailed human-readable error description",
  "data": null
}
```

---

## 1. Authentication Endpoints (`/api/auth`)

### `POST /api/auth/register`
- **Auth**: Public
- **Role**: None
- **Description**: Registers a new Student account.
- **Request Body**:
```json
{
  "fullName": "Alex Student",
  "email": "alex.student@campus.edu",
  "password": "Password@123",
  "role": "STUDENT",
  "studentId": "STU-2024-001"
}
```
- **Success Response (`201 Created`)**:
```json
{
  "success": true,
  "message": "User registered successfully",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiJ9...",
    "user": {
      "id": 6,
      "fullName": "Alex Student",
      "email": "alex.student@campus.edu",
      "role": "STUDENT",
      "studentId": "STU-2024-001",
      "departmentId": null,
      "departmentName": null
    }
  }
}
```

### `POST /api/auth/login`
- **Auth**: Public
- **Role**: None
- **Description**: Authenticates user credentials and returns JWT token.
- **Request Body**:
```json
{
  "email": "alex.student@campus.edu",
  "password": "Password@123"
}
```
- **Success Response (`200 OK`)**: Standard `AuthResponse` with JWT token and user profile.

### `GET /api/auth/me`
- **Auth**: Required (`Authorization: Bearer <token>`)
- **Role**: All Roles (`STUDENT`, `STAFF`, `ADMIN`)
- **Description**: Fetches current authenticated user profile.
- **Success Response (`200 OK`)**: Returns `UserDto`.

---

## 2. Student Grievance Endpoints (`/api/student`)

### `POST /api/student/complaints`
- **Auth**: Required (`Authorization: Bearer <token>`)
- **Role**: `STUDENT`
- **Content-Type**: `multipart/form-data`
- **Form Parameters**:
  - `title` (String, Required, 5-150 chars)
  - `categoryId` (Long, Required)
  - `description` (String, Required, min 10 chars)
  - `priority` (String, Optional: `LOW`, `MEDIUM`, `HIGH`, `URGENT`, default `MEDIUM`)
  - `photo` (MultipartFile, Optional, Max 5MB, `.jpg`, `.jpeg`, `.png`, `.webp`, `.pdf`, `.doc`, `.docx`)
- **Success Response (`201 Created`)**:
```json
{
  "success": true,
  "message": "Complaint created and auto-routed successfully",
  "data": {
    "id": 10,
    "ticketNumber": "CG-202609-1005",
    "studentId": 6,
    "studentName": "Alex Student",
    "studentEmail": "alex.student@campus.edu",
    "categoryId": 1,
    "categoryName": "HOSTEL",
    "departmentId": 1,
    "departmentName": "Hostel Department",
    "title": "Water Leakage in Room 204",
    "description": "The bathroom tap is leaking continuously",
    "attachmentUrl": "/uploads/a8f1e2c3-4b5a.png",
    "priority": "HIGH",
    "status": "ASSIGNED",
    "resolutionRemarks": null,
    "resolvedAt": null,
    "isEscalated": false,
    "escalatedAt": null,
    "createdAt": "2026-09-18T10:00:00",
    "updatedAt": "2026-09-18T10:00:00",
    "feedback": null
  }
}
```

### `GET /api/student/complaints`
- **Auth**: Required
- **Role**: `STUDENT`
- **Description**: Returns all complaints submitted by the authenticated student.
- **Success Response (`200 OK`)**: List of `ComplaintResponseDto`.

### `POST /api/student/complaints/{id}/feedback`
- **Auth**: Required
- **Role**: `STUDENT`
- **Description**: Submits rating and comments for a `RESOLVED` complaint owned by the student.
- **Request Body**:
```json
{
  "rating": 5,
  "comments": "Great service and fast repair!"
}
```
- **Success Response (`201 Created`)**: Returns `FeedbackDto`.

---

## 3. Complaint Details & Audit Endpoints (`/api/complaints`)

### `GET /api/complaints/{id}`
- **Auth**: Required
- **Role**: `STUDENT` (Owner only), `STAFF` (Assigned Department only), `ADMIN` (All)
- **Description**: Fetches detailed complaint record by ID (IDOR Protected).
- **Success Response (`200 OK`)**: `ComplaintResponseDto`.

### `GET /api/complaints/{id}/history`
- **Auth**: Required
- **Role**: `STUDENT` (Owner only), `STAFF` (Assigned Department only), `ADMIN` (All)
- **Description**: Returns visual status history timeline for a complaint.
- **Success Response (`200 OK`)**:
```json
{
  "success": true,
  "message": "Complaint status history timeline retrieved successfully",
  "data": [
    {
      "id": 1,
      "complaintId": 10,
      "previousStatus": null,
      "newStatus": "RAISED",
      "changedByUserId": 6,
      "changedByUserName": "Alex Student",
      "remarks": "Complaint submitted by student",
      "createdAt": "2026-09-18T10:00:00"
    },
    {
      "id": 2,
      "complaintId": 10,
      "previousStatus": "RAISED",
      "newStatus": "ASSIGNED",
      "changedByUserId": 6,
      "changedByUserName": "Alex Student",
      "remarks": "Auto-routed to Hostel Department",
      "createdAt": "2026-09-18T10:00:05"
    }
  ]
}
```

---

## 4. Staff Endpoints (`/api/staff`)

### `GET /api/staff/complaints`
- **Auth**: Required
- **Role**: `STAFF`, `ADMIN`
- **Description**: Returns all complaints assigned to the staff member's registered department.
- **Success Response (`200 OK`)**: List of `ComplaintResponseDto`.

### `PUT /api/staff/complaints/{id}/status`
- **Auth**: Required
- **Role**: `STAFF`, `ADMIN`
- **Description**: Updates complaint status (`ASSIGNED` → `IN_PROGRESS`, `IN_PROGRESS` → `RESOLVED`).
- **Request Body**:
```json
{
  "status": "RESOLVED",
  "resolutionRemarks": "Replaced damaged plumbing valve. Pressure verified."
}
```
- **Success Response (`200 OK`)**: Updated `ComplaintResponseDto`.

---

## 5. Admin Analytics & Governance (`/api/admin`)

### `GET /api/admin/analytics/summary`
- **Auth**: Required
- **Role**: `ADMIN`
- **Query Parameters**:
  - `fromDate` (Optional ISO DateTime string: `2026-09-01T00:00:00`)
  - `toDate` (Optional ISO DateTime string: `2026-09-30T23:59:59`)
- **Description**: Computes overall institution grievance metrics.
- **Success Response (`200 OK`)**:
```json
{
  "success": true,
  "message": "Admin analytics summary retrieved successfully",
  "data": {
    "summaryCards": {
      "totalComplaints": 4,
      "raisedCount": 0,
      "assignedCount": 1,
      "inProgressCount": 1,
      "resolvedCount": 1,
      "escalatedCount": 1
    },
    "complaintsByCategory": [
      { "categoryName": "HOSTEL", "count": 1 },
      { "categoryName": "MESS", "count": 1 },
      { "categoryName": "ACADEMIC", "count": 1 },
      { "categoryName": "INFRASTRUCTURE", "count": 1 }
    ],
    "departmentEscalations": [
      { "departmentName": "Academic Department", "escalationCount": 1 }
    ],
    "resolutionMetrics": {
      "resolutionRatePercentage": 25.0,
      "averageResolutionTimeHours": 125.3,
      "averageFeedbackRating": 5.0
    }
  }
}
```

### `POST /api/admin/escalate-now`
- **Auth**: Required
- **Role**: `ADMIN`
- **Description**: Triggers manual background SLA escalation scanner.
- **Success Response (`200 OK`)**: `ApiResponse<String>`.

---

## 6. Notification Endpoints (`/api/notifications`)

### `GET /api/notifications`
- **Auth**: Required
- **Role**: All Roles
- **Description**: Returns all notifications for the authenticated user.

### `GET /api/notifications/unread-count`
- **Auth**: Required
- **Role**: All Roles
- **Description**: Returns number of unread notifications.

### `PUT /api/notifications/{id}/read`
- **Auth**: Required
- **Role**: All Roles
- **Description**: Marks single notification as read (User isolation enforced).

### `PUT /api/notifications/read-all`
- **Auth**: Required
- **Role**: All Roles
- **Description**: Marks all notifications for user as read.
