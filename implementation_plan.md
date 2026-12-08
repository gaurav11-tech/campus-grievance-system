# Campus Complaint & Grievance Redressal System — Requirement Analysis & System Design (Phases 0 & 1)

## Executive Summary
The **Campus Complaint & Grievance Redressal System** is an enterprise-grade web application designed for academic institutions to manage, route, track, resolve, and escalate student complaints with strict Service-Level Agreement (SLA) accountability.

This document presents the **Phase 0 (Requirement Analysis)** and **Phase 1 (System Design)** specifications produced according to the project's PRD and master prompt.

---

# PHASE 0 — REQUIREMENT ANALYSIS

## 1. Project Context & Objectives
- **Primary Goal**: Build an institution-wide grievance management portal emphasizing service-level accountability, automatic department routing, SLA-based escalation, role-based access, transparent auditing, and analytics.
- **Key Differentiator**: Automated workflow state engine with `@Scheduled` background escalation and transparent audit history for every grievance.

## 2. Functional Requirements (FR)

### Module 1: User Management & Authentication (FR-1)
- **FR-1.1 Student Registration**: Students can register with full name, email, password, student ID/roll number, and department/year.
- **FR-1.2 Authentication**: JWT-based login for `STUDENT`, `STAFF`, and `ADMIN`. Passwords hashed with BCrypt.
- **FR-1.3 Profile Management**: Users can view their profile information and assigned role.

### Module 2: Complaint Submission & Auto-Routing (FR-2)
- **FR-2.1 Complaint Creation**: Students submit grievances with Title, Category, Detailed Description, Priority level, and optional Photo attachment (Max 5 MB, JPEG/PNG/WEBP).
- **FR-2.2 Categories**: Standard categories: `HOSTEL`, `MESS`, `ACADEMIC`, `INFRASTRUCTURE`, `OTHER`.
- **FR-2.3 Auto-Routing Engine**: Upon creation, system automatically looks up the department assigned to the category, assigns the complaint, changes status from `RAISED` to `ASSIGNED`, and logs a `StatusHistory` record.

### Module 3: Complaint Tracking & Processing (FR-3)
- **FR-3.1 Student Tracking**: Students can view their submitted complaints, search/filter by status/category, view complete details, resolution notes, and visual status history timeline.
- **FR-3.2 Staff Complaint Processing**: Staff members view grievances routed strictly to their department. They can update status to `IN_PROGRESS` or `RESOLVED`, adding resolution remarks and action details.
- **FR-3.3 Department Isolation**: Staff are strictly forbidden from viewing or modifying complaints outside their assigned department.

### Module 4: Auto-Escalation Engine (FR-4)
- **FR-4.1 Scheduled Background Scanner**: A Spring `@Scheduled` background job executes daily.
- **FR-4.2 SLA Evaluation**: Identifies complaints in `IN_PROGRESS` status exceeding the configured SLA threshold (Default: 5 days).
- **FR-4.3 Automated Escalation**: Overdue complaints automatically transition to `ESCALATED`, a `StatusHistory` audit record is written, and an Admin notification is generated.
- **FR-4.4 Idempotency**: Ensures previously escalated or resolved complaints are never re-escalated.

### Module 5: Student Feedback & Rating (FR-5)
- **FR-5.1 Post-Resolution Feedback**: Once a complaint reaches `RESOLVED` status, the student can rate the resolution quality (1 to 5 stars) and submit qualitative feedback comments.
- **FR-5.2 Validation**: Feedback is blocked if complaint status is not `RESOLVED` or if feedback has already been submitted.

### Module 6: Admin Dashboard & System Governance (FR-6)
- **FR-6.1 System Dashboard**: Admin monitors overall institution metrics (Total, Raised, Assigned, In-Progress, Resolved, Escalated).
- **FR-6.2 Analytics**: Visual breakdown of complaints by department, category distribution, SLA compliance rate, average resolution time (days/hours), department performance metrics, and satisfaction scores.
- **FR-6.3 System Management**: Admin can manage users, department mappings, categories, and SLA configuration defaults.

### Module 7: Notifications & Audit Trail (FR-7)
- **FR-7.1 Audit Logging**: Every status change creates an immutable `StatusHistory` entry recording `complaint_id`, `previous_status`, `new_status`, `changed_by_user`, `timestamp`, and `remarks`.
- **FR-7.2 In-App Notifications**: Real-time/persisted notification events for assignment, status updates, resolution, and escalations.

---

## 3. Non-Functional Requirements (NFR)
- **NFR-1 Security**: Spring Security with stateless JWT stateless filter, Role-Based Access Control (RBAC), Method-level security (`@PreAuthorize`), input sanitization, and BCrypt password encryption (strength 10).
- **NFR-2 Performance**: Fast REST endpoints (<200ms API response time), optimized JPA queries using indexed foreign keys, server-side pagination for complaint lists.
- **NFR-3 Maintainability & Clean Architecture**: Controller → Service → Repository layering, DTO pattern (no database entities exposed over REST), `@RestControllerAdvice` global exception handling with structured error payloads.
- **NFR-4 UX/UI Excellence**: Modern, responsive React single-page application with sleek styling (dark/light contrast palette, dynamic badges, glassmorphism elements, micro-animations, loading skeletons, responsive drawer navigation).

---

## 4. Role-Permission Matrix

| Feature / Endpoint | STUDENT | STAFF | ADMIN |
| :--- | :---: | :---: | :---: |
| Register / Login | Yes | Yes (Admin Created / Login) | Yes |
| Submit Complaint | Yes | No | No |
| View Own Complaints | Yes | N/A | Yes |
| View Dept Complaints | No | Yes (Assigned Dept Only) | Yes (All Depts) |
| Update Status (`IN_PROGRESS`/`RESOLVED`) | No | Yes (Dept Complaints) | Yes |
| View SLA Escalated List | No | No | Yes |
| Submit Feedback | Yes (Own Resolved Complaints) | No | No |
| View Analytics & Stats | No | No | Yes |
| Manage Users & Depts | No | No | Yes |

---

## 5. Key Business Rules
1. **Creation & Auto-Routing**: Creating a complaint immediately routes it to the corresponding Department based on Category (`HOSTEL` → Hostel Dept, `MESS` → Mess Dept, `ACADEMIC` → Academic Dept, `INFRASTRUCTURE` → Maintenance Dept, `OTHER` → General Admin Dept). Status transitions `RAISED` → `ASSIGNED`.
2. **Authorized State Transitions**:
   - `RAISED` → `ASSIGNED` (System Auto-routing)
   - `ASSIGNED` → `IN_PROGRESS` (Staff pick-up)
   - `IN_PROGRESS` → `RESOLVED` (Staff resolution with remarks)
   - `IN_PROGRESS` → `ESCALATED` (System SLA Escalation Job)
   - Arbitrary status skips or backward transitions are forbidden.
3. **Feedback Constraints**: Feedback (Rating 1–5 + Comments) can ONLY be submitted by the student who created the complaint, ONLY when status is `RESOLVED`, and ONLY once per complaint.
4. **SLA Escalation**: Background task scans daily for complaints where status = `IN_PROGRESS` and `updated_at` (or `assigned_at`) < (`NOW` - SLA_DAYS). Transitions state to `ESCALATED` and emits Admin alert.
5. **Data Privacy & Isolation**: Staff can query complaints associated with their department ID ONLY. Direct endpoint invocation with unauthorized complaint ID will yield `403 Forbidden`.

---

## 6. PRD Ambiguities & Clarifying Assumptions
1. **Photo Upload Storage**: 
   - *Assumption*: Images will be stored on local disk under `uploads/complaints/` with uniquely generated UUID filenames. Served via Spring Boot static resource mapping (`/uploads/**`). Standardized interface `FileStorageService` will be implemented to enable seamless cloud (AWS S3) migration if required.
2. **Initial Status & Department Mapping**:
   - *Assumption*: Auto-routing occurs within the same database transaction upon complaint creation. The initial record is inserted with `RAISED`, immediately updated to `ASSIGNED`, and two initial status history entries (`RAISED`, `ASSIGNED`) are created to guarantee clean auditing.
3. **Staff Account Creation**:
   - *Assumption*: Admin creates or assigns Staff accounts to specific Departments. Seed scripts will provide initial Staff and Admin users.

---

# PHASE 1 — SYSTEM DESIGN

## 1. High-Level Architecture Overview

```mermaid
graph TD
    Client["React 18 SPA (Vite / React Router / Axios)"]
    
    subgraph Spring Boot Backend Application
        Security["Spring Security & JWT Filter"]
        Controller["REST Controllers Layer"]
        Service["Business Logic & Service Layer"]
        RoutingEngine["Auto-Routing Module"]
        Scheduler["@Scheduled SLA Escalation Job"]
        Repo["Spring Data JPA Repositories"]
    end
    
    Database[(MySQL Database)]
    FileStore["Local File System (uploads/complaints)"]
    
    Client <-->|REST / JSON + JWT Header| Security
    Security --> Controller
    Controller --> Service
    Service --> RoutingEngine
    Scheduler --> Service
    Service --> Repo
    Service --> FileStore
    Repo <-->|Hibernate / JDBC| Database
```

---

## 2. Frontend Architecture (React.js SPA)

### Structure
- **Tech Stack**: React 18, React Router v6, Axios, Lucide Icons, Custom Vanilla CSS Design Tokens (Dark Accent Modern Theme).
- **State Management**:
  - `AuthContext`: Manages JWT token, current user details, role permissions, login/logout state.
  - `NotificationContext`: Manages global toast alerts and unread in-app notification badges.
- **Route Guarding**:
  - `<ProtectedRoute allowedRoles={['STUDENT']}>`
  - `<ProtectedRoute allowedRoles={['STAFF']}>`
  - `<ProtectedRoute allowedRoles={['ADMIN']}>`

### Page & Component Roadmap
```
src/
├── assets/
├── components/
│   ├── common/ (Header, Sidebar, Navbar, StatCard, Badge, Modal, Toast, LoadingSpinner)
│   ├── complaint/ (ComplaintCard, ComplaintTable, StatusTimeline, ComplaintFilter, FeedbackForm)
│   └── analytics/ (MetricCard, CategoryChart, DeptPerformanceTable)
├── context/
│   ├── AuthContext.jsx
│   └── NotificationContext.jsx
├── pages/
│   ├── auth/ (LoginPage.jsx, RegisterPage.jsx)
│   ├── student/ (StudentDashboard.jsx, CreateComplaintPage.jsx, MyComplaintsPage.jsx, ComplaintDetailPage.jsx)
│   ├── staff/ (StaffDashboard.jsx, AssignedComplaintsPage.jsx, ProcessComplaintPage.jsx)
│   └── admin/ (AdminDashboard.jsx, UserManagementPage.jsx, DepartmentPage.jsx, AllComplaintsPage.jsx, EscalatedComplaintsPage.jsx, AnalyticsPage.jsx)
├── services/ (api.js, authService.js, complaintService.js, adminService.js)
├── utils/ (formatters.js, constants.js)
├── App.jsx
└── main.jsx
```

---

## 3. Spring Boot Backend Architecture

### Package Layout (`com.campus.grievance`)
```
src/main/java/com/campus/grievance/
├── config/             # CORS, Security, WebMvc, Async/Scheduler Config
├── controller/         # AuthController, StudentController, StaffController, AdminController, ComplaintController, DepartmentController
├── dto/                # Request/Response DTOs (auth, complaint, department, feedback, user, analytics)
├── entity/             # User, Role, Department, Category, Complaint, StatusHistory, Feedback, Notification
├── exception/          # Custom Exceptions (ResourceNotFound, BusinessRuleViolation, UnauthorizedException, GlobalExceptionHandler)
├── mapper/             # Entity <-> DTO Mappers
├── notification/       # NotificationService & Event Handlers
├── repository/         # UserRepository, DepartmentRepository, CategoryRepository, ComplaintRepository, StatusHistoryRepository, FeedbackRepository, NotificationRepository
├── scheduler/          # SLAEscalationScheduler
├── security/           # JwtTokenProvider, JwtAuthFilter, UserDetailsServiceImpl, SecurityConfig
├── service/            # AuthService, ComplaintService, RoutingService, EscalationService, DepartmentService, UserService, AnalyticsService, FileStorageService
└── CampusGrievanceApplication.java
```

---

## 4. MySQL Database Schema & ER Design

### Entity Relationship Diagram Overview
```mermaid
erDiagram
    USERS ||--o{ COMPLAINTS : "submits"
    DEPARTMENTS ||--o{ USERS : "employs staff"
    DEPARTMENTS ||--o{ COMPLAINTS : "assigned to"
    COMPLAINT_CATEGORIES ||--o{ COMPLAINTS : "categorizes"
    COMPLAINT_CATEGORIES }|--|| DEPARTMENTS : "auto-routes to"
    COMPLAINTS ||--o{ STATUS_HISTORY : "tracks status changes"
    COMPLAINTS ||--o| FEEDBACK : "receives"
    USERS ||--o{ STATUS_HISTORY : "performs change"
    USERS ||--o{ NOTIFICATIONS : "receives"
```

### Table Definitions & Constraints

#### 1. `users`
- `id` (BIGINT, PK, AUTO_INCREMENT)
- `full_name` (VARCHAR(100), NOT NULL)
- `email` (VARCHAR(120), UNIQUE, NOT NULL)
- `password` (VARCHAR(255), NOT NULL)
- `role` (VARCHAR(20), NOT NULL) -- `STUDENT`, `STAFF`, `ADMIN`
- `student_id` (VARCHAR(50), NULLABLE) -- Student roll number
- `department_id` (BIGINT, FK -> `departments.id`, NULLABLE) -- Staff assigned department
- `created_at` (DATETIME, DEFAULT CURRENT_TIMESTAMP)
- **Indexes**: `idx_users_email` (UNIQUE), `idx_users_role`, `idx_users_department_id`

#### 2. `departments`
- `id` (BIGINT, PK, AUTO_INCREMENT)
- `name` (VARCHAR(100), UNIQUE, NOT NULL) -- Hostel, Mess, Academic, Infrastructure, Admin
- `description` (VARCHAR(255))
- `contact_email` (VARCHAR(120))
- `created_at` (DATETIME, DEFAULT CURRENT_TIMESTAMP)

#### 3. `complaint_categories`
- `id` (BIGINT, PK, AUTO_INCREMENT)
- `name` (VARCHAR(50), UNIQUE, NOT NULL) -- HOSTEL, MESS, ACADEMIC, INFRASTRUCTURE, OTHER
- `description` (VARCHAR(255))
- `default_department_id` (BIGINT, FK -> `departments.id`, NOT NULL)
- `default_sla_days` (INT, DEFAULT 5, NOT NULL)

#### 4. `complaints`
- `id` (BIGINT, PK, AUTO_INCREMENT)
- `ticket_number` (VARCHAR(30), UNIQUE, NOT NULL) -- e.g. CG-202609-0001
- `student_id` (BIGINT, FK -> `users.id`, NOT NULL)
- `category_id` (BIGINT, FK -> `complaint_categories.id`, NOT NULL)
- `department_id` (BIGINT, FK -> `departments.id`, NOT NULL)
- `title` (VARCHAR(150), NOT NULL)
- `description` (TEXT, NOT NULL)
- `attachment_url` (VARCHAR(255), NULLABLE)
- `priority` (VARCHAR(20), DEFAULT 'MEDIUM') -- LOW, MEDIUM, HIGH, URGENT
- `status` (VARCHAR(20), DEFAULT 'RAISED', NOT NULL) -- RAISED, ASSIGNED, IN_PROGRESS, RESOLVED, ESCALATED
- `resolution_remarks` (TEXT, NULLABLE)
- `resolved_at` (DATETIME, NULLABLE)
- `is_escalated` (BOOLEAN, DEFAULT FALSE)
- `escalated_at` (DATETIME, NULLABLE)
- `created_at` (DATETIME, DEFAULT CURRENT_TIMESTAMP)
- `updated_at` (DATETIME, DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP)
- **Indexes**: `idx_complaints_ticket_number` (UNIQUE), `idx_complaints_student_id`, `idx_complaints_department_id`, `idx_complaints_status`, `idx_complaints_created_at`

#### 5. `status_history`
- `id` (BIGINT, PK, AUTO_INCREMENT)
- `complaint_id` (BIGINT, FK -> `complaints.id`, NOT NULL)
- `previous_status` (VARCHAR(20), NULLABLE)
- `new_status` (VARCHAR(20), NOT NULL)
- `changed_by_user_id` (BIGINT, FK -> `users.id`, NOT NULL)
- `remarks` (TEXT, NULLABLE)
- `created_at` (DATETIME, DEFAULT CURRENT_TIMESTAMP)
- **Indexes**: `idx_status_history_complaint_id`

#### 6. `feedback`
- `id` (BIGINT, PK, AUTO_INCREMENT)
- `complaint_id` (BIGINT, FK -> `complaints.id`, UNIQUE, NOT NULL)
- `student_id` (BIGINT, FK -> `users.id`, NOT NULL)
- `rating` (INT, CHECK (rating >= 1 AND rating <= 5), NOT NULL)
- `comments` (TEXT)
- `created_at` (DATETIME, DEFAULT CURRENT_TIMESTAMP)

#### 7. `notifications`
- `id` (BIGINT, PK, AUTO_INCREMENT)
- `user_id` (BIGINT, FK -> `users.id`, NOT NULL)
- `title` (VARCHAR(100), NOT NULL)
- `message` (TEXT, NOT NULL)
- `reference_id` (BIGINT, NULLABLE) -- complaint_id
- `is_read` (BOOLEAN, DEFAULT FALSE)
- `created_at` (DATETIME, DEFAULT CURRENT_TIMESTAMP)
- **Indexes**: `idx_notifications_user_id_is_read`

---

## 5. Security Architecture (Spring Security + JWT)

```mermaid
sequenceDiagram
    participant React as React Frontend
    participant Filter as JwtAuthenticationFilter
    participant Provider as JwtTokenProvider
    participant Controller as REST Controller
    
    React->>Filter: Request with Header "Authorization: Bearer <token>"
    alt Token Missing or Invalid
        Filter-->>React: 401 Unauthorized (JSON response)
    else Token Valid
        Filter->>Provider: Validate and extract email & roles
        Provider-->>Filter: Valid Claims & GrantedAuthorities
        Filter->>Filter: Set SecurityContextHolder authentication
        Filter->>Controller: Forward request to Controller
        Controller-->>React: 200 OK + Data Payload
    end
```

---

## 6. Auto-Routing Architecture

```mermaid
flowchart TD
    A[Student Submits Complaint] --> B[Complaint Service Received]
    B --> C[Fetch Category Record from DB]
    C --> D[Identify Target Department ID from Category Mappings]
    D --> E[Set Complaint Department ID]
    E --> F[Set Status to ASSIGNED]
    F --> G[Save Complaint Entity]
    G --> H[Create Status History Record: RAISED -> ASSIGNED]
    H --> I[Generate In-App Notification for Dept Staff]
    I --> J[Return Created Complaint DTO]
```

---

## 7. Auto-Escalation Engine Architecture

```mermaid
flowchart TD
    Start[Spring @Scheduled Cron Trigger: Daily 00:00] --> Query[Query DB: Status = IN_PROGRESS AND is_escalated = FALSE]
    Query --> Loop{For Each Complaint}
    Loop --> Check[Calculate Days in IN_PROGRESS: NOW - updated_at]
    Check --> Cond{Days > SLA_DAYS?}
    Cond -- Yes --> Escalate[Update Status = ESCALATED, is_escalated = TRUE, escalated_at = NOW]
    Escalate --> LogHist[Add StatusHistory Entry: IN_PROGRESS -> ESCALATED]
    LogHist --> Alert[Create Admin Notification Alert]
    Cond -- No --> Skip[Skip Complaint]
    Skip --> Loop
    Alert --> Loop
    Loop -- Complete --> End[Task Done & Logged]
```

---

## 8. Development Roadmap (Phases 2 to 15)

- **Phase 2 — Database Setup**: Write normalized MySQL DDL SQL schema, indexes, constraints, and BCrypt-hashed seed scripts.
- **Phase 3 — Backend Foundation**: Scaffold Maven Spring Boot 3.x project, dependencies, application.properties config.
- **Phase 4 — Entity & Repository Layer**: Define JPA entities with proper mappings, create Spring Data Repositories.
- **Phase 5 — Authentication & Security**: Implement JWT Filter, Token Provider, Security Config, Login/Register APIs.
- **Phase 6 — Core Complaint Management**: Implement DTOs, Mappers, Student submit API, Staff update API, History API.
- **Phase 7 — Auto-Routing Engine**: Implement category-department lookup, service transactional routing logic.
- **Phase 8 — Auto-Escalation Scheduler**: Implement `@Scheduled` background task, SLA criteria query, idempotent transition.
- **Phase 9 — Feedback & Notifications**: Implement feedback submit/get APIs, in-app notification engine.
- **Phase 10 — Admin Analytics**: Implement aggregation queries for dashboard counters, category/dept metrics.
- **Phase 11 — React Frontend Setup & Pages**: Scaffold Vite React app, setup design system, routing, page views.
- **Phase 12 — Frontend / Backend Integration**: Connect React services with Axios JWT interceptors, connect forms & tables.
- **Phase 13 — Testing & Verification**: Write JUnit 5 / Mockito unit & integration tests, test API security boundaries.
- **Phase 14 — Documentation**: Create comprehensive README.md, Postman collection, Viva Q&A bank.
- **Phase 15 — Deployment Readiness**: Prepare Docker/Cloud configs, CORS settings, env sample files.

---

# Verification Plan

### Automated Verification
- We will write and run JUnit 5 unit and integration tests covering:
  - User registration & login with JWT generation.
  - Auto-routing service mapping categories to departments.
  - SLA Escalation scheduler logic and idempotency.
  - Role-based security access checks.

### Manual Verification
- Test all user workflows end-to-end via React UI and Postman API collection.
- Verify status timeline rendering, student feedback submission, and admin analytics calculations.

---

> [!IMPORTANT]
> **PHASE 0 & PHASE 1 COMPLETE**
> Requirement Analysis and System Design are fully prepared. Please review the plan above and provide your approval to begin implementation starting with Phase 2 (Database DDL & Seed Data) and Phase 3 (Spring Boot Backend Scaffold).
