# Campus Grievance System

An enterprise-grade, institutional **Campus Complaint & Grievance Redressal System** built with **React 19**, **Vite 8**, **Spring Boot 3.x**, **Spring Security (JWT)**, **Spring Data JPA**, and **MySQL**.

The system automates the complete grievance management lifecycle—from student complaint submission with category auto-routing, real-time status tracking, and department-isolated staff resolution to background SLA-based escalation scanning, in-app notifications, post-resolution student ratings, and admin performance analytics.

---

## Executive Overview
In academic institutions, manual or paper-based grievance redressal suffers from delayed resolutions, lack of department accountability, untracked Service-Level Agreements (SLAs), and poor transparency.

The **Campus Grievance System** resolves these challenges by providing:
- **Centralized Grievance Registration**: Students submit detailed complaints with priority levels and optional photo attachments (validating max 5MB size limits).
- **Automated Category-to-Department Routing**: Complaints are immediately auto-routed to the responsible department upon creation (`HOSTEL` → Hostel Dept, `MESS` → Mess Dept, `ACADEMIC` → Academic Dept, `INFRASTRUCTURE` → Infrastructure Dept, `OTHER` → General Administration).
- **Role-Based Workflows**: Dedicated interfaces and authorization rules for `STUDENT`, `STAFF`, and `ADMIN` users.
- **SLA Escalation Engine**: A Spring `@Scheduled` background engine daily evaluates complaints in `IN_PROGRESS` state. Overdue complaints exceeding SLA limits are automatically transitioned to `ESCALATED` with instant Admin alerts.
- **Transparent Audit Trail**: Every status transition generates an immutable `StatusHistory` record recording the previous status, new status, timestamp, changed by user, and remarks.
- **Post-Resolution Ratings**: Students rate resolution quality (1 to 5 stars) with qualitative feedback once complaints are `RESOLVED`.
- **Institution Analytics**: Admin dashboard providing real-time metrics on total complaints, category distributions, department escalations, resolution rates, average resolution times, and customer satisfaction scores with date range filters.

---

## Key Features

### Student Module
- **Registration & Authentication**: Secure account creation with Student ID/Roll Number and BCrypt password encryption.
- **Grievance Submission**: Submit complaints specifying title, category, description, priority (`LOW`, `MEDIUM`, `HIGH`, `URGENT`), and optional file attachment. (Department selection is hidden; backend auto-routes ticket).
- **Real-Time Tracking**: Search and filter submitted grievances by ticket number (`CG-YYYYMM-XXXX`), status, and category.
- **Visual Status Timeline**: Track step-by-step history audit trail (`RAISED` → `ASSIGNED` → `IN_PROGRESS` → `RESOLVED` / `ESCALATED`).
- **Resolution Rating**: Provide 1–5 star rating and feedback comments upon complaint resolution.

### Staff Module
- **Department-Isolated Dashboard**: Staff view complaints assigned strictly to their registered department (`Hostel`, `Mess`, `Academic`, `Infrastructure`, `General Administration`).
- **Ticket Processing**: Pick up `ASSIGNED` complaints to `IN_PROGRESS` status and mark issues `RESOLVED` with mandatory `resolutionRemarks`.

### Admin Module
- **Analytics Summary**: Real-time institution dashboard displaying total complaints, raised, assigned, in-progress, resolved, escalated counts, resolution rate %, average resolution time in hours/days, and satisfaction rating.
- **Filterable Metrics**: Query analytics summary using optional date range filters (`fromDate`, `toDate`).
- **SLA Manual Trigger**: Execute background SLA escalation scanner on-demand.
- **Escalation Monitor**: Dedicated overview of all overdue complaints across departments.
- **User & Department Management**: Directory of registered students, staff, admins, and department configurations.

### System & Infrastructure
- **Stateless JWT Security**: Stateless authentication with custom Bearer token filter.
- **In-App Notifications**: Real-time notification bell with unread badge counter, notification drawer list, and mark-as-read controls.
- **Secure File Storage**: File uploads validated for size (<= 5MB), extension whitelist (`.jpg`, `.jpeg`, `.png`, `.webp`, `.pdf`, `.doc`, `.docx`), executable rejection (`.exe`, `.php`, `.jsp`), path traversal sequence protection, and safe UUID renaming.

---

## Technology Stack

### Frontend
- **Framework**: React 19 (`react` ^19.2.8, `react-dom` ^19.2.8)
- **Build Tool**: Vite 8 (`vite` ^8.3.0)
- **Routing**: React Router DOM v7 (`react-router-dom` ^7.18.4)
- **HTTP Client**: Axios (`axios` ^1.20.0)
- **Icons**: Lucide React (`lucide-react` ^1.46.0)
- **Styling**: Modern Vanilla CSS with dark accent themes, HSL colors, responsive grid layouts, and dynamic status badges.

### Backend
- **Framework**: Spring Boot 3.x (Java 17+)
- **Security**: Spring Security, Stateless JWT (`jjwt` 0.11.5), BCrypt Password Encoder
- **Persistence**: Spring Data JPA, Hibernate ORM
- **Scheduling**: Spring `@Scheduled` Background Task Scheduler
- **Validation**: Jakarta Bean Validation (`jakarta.validation`)

### Database
- **Engine**: MySQL 8.0+

---

## System Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                    React 18 SPA Frontend                     │
│         (React Router / Axios / Context / Lucide React)      │
└──────────────────────────────┬──────────────────────────────┘
                               │ REST / JSON (Authorization: Bearer <token>)
                               ▼
┌─────────────────────────────────────────────────────────────┐
│                   Spring Boot 3.x Backend                   │
│                                                             │
│   ┌─────────────────────────────────────────────────────┐   │
│   │    Spring Security & JwtAuthenticationFilter       │   │
│   └──────────────────────────┬──────────────────────────┘   │
│                              ▼                              │
│   ┌─────────────────────────────────────────────────────┐   │
│   │    REST Controllers (Auth, Student, Staff, Admin)  │   │
│   └──────────────────────────┬──────────────────────────┘   │
│                              ▼                              │
│   ┌─────────────────────────────────────────────────────┐   │
│   │    Service Layer (Routing, SLA Engine, Analytics)   │   │
│   └──────────────────────────┬──────────────────────────┘   │
│                              ▼                              │
│   ┌─────────────────────────────────────────────────────┐   │
│   │    Spring Data JPA Repositories                     │   │
│   └──────────────────────────┬──────────────────────────┘   │
└──────────────────────────────┼──────────────────────────────┘
                               │ Hibernate JDBC
                               ▼
┌─────────────────────────────────────────────────────────────┐
│                   MySQL 8.0+ Database                       │
└─────────────────────────────────────────────────────────────┘
```

---

## Project Folder Structure

```
final project/
├── backend/
│   ├── src/main/java/com/campus/grievance/
│   │   ├── config/            # SecurityConfig, WebMvcConfig
│   │   ├── controller/        # Auth, Student, Staff, Admin, Notification Controllers
│   │   ├── dto/               # Request & Response Data Transfer Objects
│   │   ├── entity/            # User, Role, Department, Category, Complaint, StatusHistory, Feedback, Notification
│   │   ├── exception/         # Custom Exceptions & GlobalExceptionHandler
│   │   ├── repository/        # Spring Data JPA Repositories
│   │   ├── scheduler/         # SLAEscalationScheduler
│   │   ├── security/          # JwtTokenProvider, JwtAuthFilter, CustomUserDetails
│   │   └── service/           # AuthService, ComplaintService, RoutingService, AnalyticsService, NotificationService
│   ├── src/test/java/         # Unit & E2E Integration Tests (48 Tests)
│   └── pom.xml
├── frontend/
│   ├── src/
│   │   ├── components/common/ # Navbar, Sidebar, StatusBadge, NotificationBell, LoadingSpinner, ErrorMessage
│   │   ├── context/           # AuthContext, NotificationContext
│   │   ├── pages/             # Auth, Student, Staff, Admin Pages
│   │   ├── services/          # api.js, authService, complaintService, feedbackService, adminService
│   │   ├── App.jsx
│   │   └── index.css
│   ├── .env
│   ├── package.json
│   └── vite.config.js
├── database/
│   └── seed.sql               # MySQL DDL Schema & Seed Data
└── docs/                      # Technical Documentation & Diagrams
```

---

## User Roles & Permissions

| Feature / Endpoint | STUDENT | STAFF | ADMIN |
| :--- | :---: | :---: | :---: |
| Register & Login | Yes | Login | Login |
| Submit Complaint | Yes | No | No |
| View Own Complaints | Yes | No | Yes |
| View Assigned Dept Complaints | No | Yes (Dept Only) | Yes (All Depts) |
| Process Ticket (`IN_PROGRESS`/`RESOLVED`) | No | Yes (Dept Complaints) | Yes |
| Submit Feedback | Yes (Own Resolved) | No | No |
| View System Analytics | No | No | Yes |
| Trigger Manual SLA Job | No | No | Yes |
| User & Department Management | No | No | Yes |

---

## Complaint Lifecycle State Machine

```
   [Student Submits]
          │
          ▼
      (RAISED) ───[Backend Auto-Routing]───► (ASSIGNED)
                                                 │
                                           [Staff Pick-up]
                                                 │
                                                 ▼
                                           (IN_PROGRESS)
                                                 │
                        ┌────────────────────────┴────────────────────────┐
                  [Within SLA]                                      [SLA Exceeded]
                        │                                                 │
                        ▼                                                 ▼
                   (RESOLVED)                                        (ESCALATED)
                        │                                                 │
                 [Student Feedback]                                [Admin Notification]
```

### Status Descriptions
1. **`RAISED`**: Initial complaint creation state recorded in status history audit trail.
2. **`ASSIGNED`**: Automatically set immediately upon creation when auto-routed to responsible department.
3. **`IN_PROGRESS`**: Set by Department Staff when actively inspecting or repairing the grievance. **SLA duration measurement starts from this timestamp**.
4. **`RESOLVED`**: Set by Department Staff upon completing issue resolution with mandatory `resolutionRemarks`. Unlocks student feedback rating.
5. **`ESCALATED`**: Set automatically by `SLAEscalationScheduler` when an `IN_PROGRESS` complaint exceeds configured SLA days (Default: 5 days).

---

## Automatic Category-to-Department Routing

| Complaint Category | Default Responsible Department | Default SLA Threshold |
| :--- | :--- | :---: |
| `HOSTEL` | Hostel Department | 5 Days |
| `MESS` | Mess Department | 3 Days |
| `ACADEMIC` | Academic Department | 5 Days |
| `INFRASTRUCTURE` | Infrastructure Department | 3 Days |
| `OTHER` | General Administration | 5 Days |

---

## SLA Escalation Engine
- **Scheduler**: `@Scheduled(cron = "0 0 1 * * ?")` runs daily at 01:00 AM (also triggerable via `POST /api/admin/escalate-now`).
- **SLA Calculation Basis**: SLA time elapsed is calculated from `status_history` timestamp when complaint entered `IN_PROGRESS` state (`LocalDateTime.now() - inProgressStartTimestamp`).
- **Idempotency**: Complaints with `is_escalated = TRUE` or status = `ESCALATED`/`RESOLVED` are skipped to prevent duplicate escalations.
- **Alert Event**: Generates in-app notifications to all registered `ADMIN` users upon escalation breach.

---

## Security Architecture

1. **Password Hashing**: Passwords encrypted using BCrypt (`strength 10`). Passwords are never stored in plaintext, logged, or returned in DTOs.
2. **Stateless JWT**: Signed JWT token containing `email` and `roles` claims. Missing or modified tokens return `401 Unauthorized`.
3. **IDOR Protection**: Backend verifies object ownership on all requests (`complaint.getStudent().getId().equals(user.getId())`). Unauthorized direct object reference attempts return `403 Forbidden`.
4. **Department Isolation**: Staff query and update logic is strictly constrained to `user.getDepartment().getId()`.
5. **File Upload Security**: Max 5MB limit check, extension whitelist (`.jpg`, `.jpeg`, `.png`, `.webp`, `.pdf`, `.doc`, `.docx`), executable file rejection (`.exe`, `.php`, `.jsp`), path traversal sequence protection (`..`), and safe UUID file renaming.
6. **XSS Escaping**: Zero instances of `dangerouslySetInnerHTML`. React JSX auto-escaping sanitizes user input rendering.

---

## REST API Directory Overview

| Method | Endpoint | Authorization | Purpose |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/auth/register` | Public | Register new Student account |
| `POST` | `/api/auth/login` | Public | Authenticate user & return JWT token |
| `GET` | `/api/auth/me` | Authenticated | Get current authenticated user profile |
| `POST` | `/api/student/complaints` | `STUDENT` | Submit new complaint with optional photo |
| `GET` | `/api/student/complaints` | `STUDENT` | Get student's submitted complaints |
| `POST` | `/api/student/complaints/{id}/feedback` | `STUDENT` | Submit rating & comments for resolved complaint |
| `GET` | `/api/complaints/{id}` | Authenticated | Get complaint details (IDOR Protected) |
| `GET` | `/api/complaints/{id}/history` | Authenticated | Get complaint status history timeline |
| `GET` | `/api/staff/complaints` | `STAFF`, `ADMIN` | Get staff department complaints queue |
| `PUT` | `/api/staff/complaints/{id}/status` | `STAFF`, `ADMIN` | Update complaint status (`IN_PROGRESS`/`RESOLVED`) |
| `GET` | `/api/admin/analytics/summary` | `ADMIN` | Get institution analytics summary metrics |
| `POST` | `/api/admin/escalate-now` | `ADMIN` | Trigger background SLA escalation scan |
| `GET` | `/api/admin/complaints` | `ADMIN` | Get all system complaints |
| `GET` | `/api/admin/escalated` | `ADMIN` | Get SLA escalated complaints |
| `GET` | `/api/admin/users` | `ADMIN` | Get registered user directory |
| `GET` | `/api/notifications` | Authenticated | Get user's in-app notifications |
| `GET` | `/api/notifications/unread-count` | Authenticated | Get unread notifications count |
| `PUT` | `/api/notifications/{id}/read` | Authenticated | Mark notification as read |
| `PUT` | `/api/notifications/read-all` | Authenticated | Mark all notifications as read |
| `GET` | `/api/categories` | Authenticated | Get complaint categories |
| `GET` | `/api/departments` | Authenticated | Get department list |
| `POST` | `/api/departments` | `ADMIN` | Create new department |

---

## Database Overview

- **`users`**: Stores user credentials, hashed passwords, roles (`STUDENT`, `STAFF`, `ADMIN`), student IDs, and department FKs.
- **`departments`**: Stores institutional departments (Hostel, Mess, Academic, Infrastructure, General Admin).
- **`complaint_categories`**: Stores categories with default department mappings and SLA thresholds.
- **`complaints`**: Core complaint records with unique ticket numbers, student FK, category FK, department FK, priority, status, and escalation flags.
- **`status_history`**: Audit log recording status transitions, user FK, timestamps, and remarks.
- **`feedback`**: Post-resolution 1-5 star ratings and qualitative student comments.
- **`notifications`**: In-app user notifications for assignment, status update, resolution, and SLA escalation events.

---

## Installation & Setup Guide

### Prerequisites
- **Java**: JDK 17 or higher
- **Build Tool**: Maven 3.8+ (or included `./mvnw`)
- **Node.js**: Node v18+ and npm
- **Database**: MySQL Server 8.0+

### Database Initialization
1. Start your MySQL Server instance.
2. Create database and seed initial data using `database/seed.sql`:
   ```bash
   mysql -u root -p < database/seed.sql
   ```

### Backend Setup
1. Navigate to the `backend/` directory:
   ```bash
   cd backend
   ```
2. Configure database credentials in `src/main/resources/application.properties` (or set environment variables):
   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/campus_grievance_db?useSSL=false&serverTimezone=UTC
   spring.datasource.username=root
   spring.datasource.password=your_mysql_password
   app.jwt.secret=9a4f2c8d7e1b5a3f6c8e9d2b4a7c1e5f8a3b6c9d2e5f8a1b4c7d0e3f6a9b2c5d
   ```
3. Compile and start Spring Boot backend server (Port 8081):
   ```bash
   ./mvnw spring-boot:run
   ```

### Frontend Setup
1. Navigate to the `frontend/` directory:
   ```bash
   cd frontend
   ```
2. Create `.env` file specifying backend API URL:
   ```env
   VITE_API_BASE_URL=http://localhost:8081/api
   ```
3. Install dependencies and start Vite development server (Port 5173):
   ```bash
   npm install
   npm run dev
   ```
4. Access the web portal at `http://localhost:5173`.

---

## Deployment & Production Readiness

For full details on production configuration, database schema management, Docker containerization, CORS security, file storage recommendations, multi-instance scheduler safety, and step-by-step cloud hosting guides (Vercel, Render, Railway, AWS RDS), please refer to the dedicated deployment guide:

👉 **[Deployment & Production Readiness Guide](docs/DEPLOYMENT.md)**

### Production Build & Local Execution

1. **Backend Packaging**:
   ```bash
   cd backend
   ./mvnw clean package -DskipTests
   java -jar target/campus-grievance-backend-1.0.0.jar
   ```

2. **Frontend Production Build**:
   ```bash
   cd frontend
   npm run build
   npm run preview
   ```

3. **Multi-Container Docker Launch**:
   ```bash
   docker-compose up --build -d
   ```

### Environment Variables Quick Reference

| Variable Name | Component | Purpose | Development Fallback / Default |
| :--- | :--- | :--- | :--- |
| `DB_URL` | Backend | MySQL JDBC Connection URL | `jdbc:mysql://localhost:3306/campus_grievance_db` |
| `DB_USERNAME` | Backend | MySQL Database Username | `root` |
| `DB_PASSWORD` | Backend | MySQL Database Password | `1234` |
| `JWT_SECRET` | Backend | 64-char HMAC-SHA256 Signing Key | Pre-configured dev key |
| `ALLOWED_ORIGINS` | Backend | Allowed CORS Frontend Domains | `http://localhost:5173,http://localhost:3000` |
| `VITE_API_BASE_URL` | Frontend | Backend API REST Base URL | `http://localhost:8081/api` |

### Current Deployment Status
- **Local Production-Build Test**: **VERIFIED** (Backend JAR packaged and verified via `/api/health`, `/api/auth/register`, `/api/auth/login`; Frontend static build succeeded).
- **Hosted Cloud Deployment**: **NOT VERIFIED** (Application is fully prepared for Vercel/Render/Railway cloud hosting; no external paid/cloud accounts were provisioned during this offline phase).

---


## Testing & Quality Verification Results

The application underwent rigorous automated and manual Quality Assurance testing during Phase 13:

### Backend Automated Test Suite
```bash
[INFO] Results:
[INFO] Tests run: 48, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```
- **Total Tests**: **48 / 48 PASSED** (0 Failures, 0 Errors)
- Includes unit tests for `AuthService`, `ComplaintService`, `RoutingService`, `SLAEscalationScheduler`, `FeedbackService`, `NotificationService`, `FileStorageService`, `JwtTokenProvider`, and end-to-end integration tests.

### Frontend Production Build
```bash
> vite build
✓ 1960 modules transformed.
dist/index.html                   0.45 kB │ gzip:   0.29 kB
dist/assets/index-DPyA8Ul0.css    7.50 kB │ gzip:   2.29 kB
dist/assets/index-CzMQUaB9.js   394.17 kB │ gzip: 117.70 kB

✓ built in 3.62s
```
- **Build Status**: **npm run build — SUCCESS** (0 compilation errors).

---

## Application Screenshot Gallery (Placeholders)

- **Login Screen**: `docs/screenshots/01_login.png`
- **Register Screen**: `docs/screenshots/02_register.png`
- **Student Dashboard**: `docs/screenshots/03_student_dashboard.png`
- **Create Complaint Form**: `docs/screenshots/04_create_complaint.png`
- **My Complaints List**: `docs/screenshots/05_my_complaints.png`
- **Complaint Details & Timeline**: `docs/screenshots/06_complaint_details.png`
- **Staff Department Dashboard**: `docs/screenshots/07_staff_dashboard.png`
- **Process Ticket Modal**: `docs/screenshots/08_process_modal.png`
- **Admin Analytics Dashboard**: `docs/screenshots/09_admin_dashboard.png`
- **In-App Notifications**: `docs/screenshots/10_notifications.png`
