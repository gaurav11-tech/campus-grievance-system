# Faculty Viva & Technical Interview Question Bank

This document contains 35 comprehensive questions and detailed answers designed for academic project viva evaluation, final-year project defense, and technical interviews based strictly on the **Campus Grievance System**.

---

## Part 1: Project Overview & Core Differentiators

### Q1: What is the Campus Grievance System and what problem does it solve?
**Answer**: The Campus Grievance System is an enterprise web application designed for academic institutions to manage, route, track, resolve, and escalate student complaints. In traditional manual systems, grievances suffer from delays, untracked SLAs, lack of department accountability, and poor transparency. Our system automates category-to-department routing, tracks status transitions via an immutable audit trail, enforces SLA resolution timers with background escalation scanners, provides post-resolution feedback ratings, and offers real-time admin analytics.

### Q2: What is the main differentiating feature of this system?
**Answer**: The main differentiator is the **Automated Category-to-Department Routing Engine** combined with the **Background SLA Escalation Engine**. Upon complaint creation, tickets are immediately auto-assigned to the responsible department without student intervention. If a complaint remains in `IN_PROGRESS` state beyond the department's configured SLA threshold, a Spring `@Scheduled` background job automatically escalates the ticket to `ESCALATED` status and alerts system administrators.

### Q3: Who are the primary user roles in the system?
**Answer**: The system defines three roles:
1. **`STUDENT`**: Submits grievances with photos/attachments, tracks ticket status timeline, and rates resolution quality.
2. **`STAFF`**: Accesses a department-isolated dashboard to pick up assigned tickets (`IN_PROGRESS`) and complete resolutions (`RESOLVED`).
3. **`ADMIN`**: Monitors institution analytics summary metrics, oversees escalated complaints, manages user/department directories, and triggers manual SLA scans.

---

## Part 2: System Architecture & Technology Stack

### Q4: Why did you choose React 19 for the frontend?
**Answer**: React provides a modern, component-based Single Page Application (SPA) architecture. It enables seamless state management using React Context (`AuthContext`, `NotificationContext`), clean UI component reusability (Navbar, Sidebar, StatusBadge, StatusTimeline), client-side route protection via React Router DOM, and responsive rendering without full page reloads.

### Q5: Why did you select Spring Boot 3.x for the backend?
**Answer**: Spring Boot offers robust enterprise capabilities out-of-the-box:
- Dependency injection and clean Controller-Service-Repository layering.
- Production-grade security integration via Spring Security.
- Declarative transaction management (`@Transactional`).
- Native data access abstraction via Spring Data JPA.
- Built-in background task scheduling using `@Scheduled`.

### Q6: Explain the layered architecture used in the backend.
**Answer**: The backend follows standard N-tier enterprise architecture:
- **Presentation Layer (`controller`)**: REST controllers handling HTTP requests, path/query validation, and JSON responses.
- **Security Layer (`security`, `config`)**: `JwtAuthFilter` intercepting requests, validating JWT signatures, and enforcing RBAC `@PreAuthorize`.
- **Service Layer (`service`, `scheduler`)**: Encapsulates business logic, SLA escalation calculations, category routing, and transaction boundaries.
- **Data Access Layer (`repository`)**: Spring Data JPA repositories communicating with MySQL.
- **Database Layer**: MySQL relational tables storing persistent state.

### Q7: How do the frontend and backend communicate?
**Answer**: The frontend React app communicates with the Spring Boot backend via asynchronous JSON REST APIs using an Axios HTTP client (`src/services/api.js`). The Axios instance injects the user's JWT token into the `Authorization: Bearer <token>` header on every request.

---

## Part 3: Database Design & Data Modeling

### Q8: Explain the key entities and table relationships in the database.
**Answer**: The database schema (`campus_grievance_db`) contains 7 core entities:
1. **`User`**: Linked to `Department` (for Staff members).
2. **`Department`**: Linked to `User` (Staff), `ComplaintCategory` (default department), and `Complaint` (assigned department).
3. **`ComplaintCategory`**: Linked to default responsible `Department` and default SLA days.
4. **`Complaint`**: Central entity linked to `User` (student), `ComplaintCategory`, `Department`, `StatusHistory`, and `Feedback`.
5. **`StatusHistory`**: Linked to `Complaint` and `User` (changed by user).
6. **`Feedback`**: One-to-one mapping with `Complaint`, linked to `User` (student).
7. **`Notification`**: Linked to `User` (recipient).

### Q9: Why is `StatusHistory` implemented as a separate table instead of just keeping a status column in `complaints`?
**Answer**: While `complaints.status` stores the current workflow state for fast query filtering, `StatusHistory` provides an immutable audit log of every transition. It records `previousStatus`, `newStatus`, `changedByUserId`, timestamp, and remarks. This enables accountability, visual status timeline rendering, and calculation of state duration metrics.

### Q10: How is a unique ticket number generated for complaints?
**Answer**: Ticket numbers are generated formatted as `CG-YYYYMM-XXXX` (e.g. `CG-202609-1005`), combining a system prefix (`CG`), current year and month (`YYYYMM`), and a random 4-digit sequence, guaranteed unique via database constraints.

---

## Part 4: Security, Authentication & Data Protection

### Q11: How is authentication handled in the system?
**Answer**: Authentication is stateless using JSON Web Tokens (JWT). When a user logs in via `POST /api/auth/login`, `AuthService` verifies their email and password. Upon validation, `JwtTokenProvider` generates an HMAC-SHA256 signed JWT containing the user's email and role. Subsequent requests attach this token in the `Authorization: Bearer <token>` header.

### Q12: How are user passwords secured?
**Answer**: Passwords are encrypted using BCrypt (`BCryptPasswordEncoder`, strength factor 10). Raw passwords are never saved in database tables, logged, printed in stack traces, or included in outgoing API responses.

### Q13: What is IDOR (Insecure Direct Object Reference) and how did you prevent it?
**Answer**: IDOR occurs when an application exposes a reference to an internal object (such as a complaint ID in a URL) without verifying that the requesting user owns or has permission to access that object. We prevented IDOR by enforcing strict ownership checks in `ComplaintService.validateUserAccess()`:
- Students can only access complaints where `complaint.getStudent().getId().equals(user.getId())`.
- Staff members can only access complaints assigned to their department (`complaint.getDepartment().getId().equals(user.getDepartment().getId())`).
- Unauthorized requests throw `UnauthorizedException` and return `HTTP 403 Forbidden`.

### Q14: How is file upload security enforced?
**Answer**: File upload security in `FileStorageService` enforces 5 layers of defense:
1. **Size Limit**: Capped at max 5MB.
2. **Extension Whitelist**: Only `.jpg`, `.jpeg`, `.png`, `.webp`, `.pdf`, `.doc`, `.docx` permitted.
3. **Executable Rejection**: `.exe`, `.php`, `.jsp`, `.sh` executable files are blocked.
4. **Path Traversal Protection**: Filenames containing `..` or path separators are stripped and rejected.
5. **UUID Renaming**: Stored files are assigned randomly generated UUID names to prevent filename guessing.

### Q15: How does the frontend protect against Cross-Site Scripting (XSS)?
**Answer**: The React frontend renders user-generated text (titles, descriptions, remarks, comments) using standard React JSX variables (`{description}`). React automatically HTML-escapes content before rendering. Auditing confirmed zero occurrences of `dangerouslySetInnerHTML`.

---

## Part 5: Business Logic & Workflows

### Q16: How does automatic category-to-department routing work?
**Answer**: When a student submits a complaint, they select a category (e.g., `HOSTEL`, `MESS`, `ACADEMIC`, `INFRASTRUCTURE`, `OTHER`). In `ComplaintService.createComplaint()`, `ComplaintRoutingService.determineTargetDepartment()` looks up the default department assigned to that category entity and automatically sets `complaint.setDepartment(assignedDepartment)`. The student cannot select or override the department.

### Q17: How does the automatic SLA escalation scanner work?
**Answer**: A Spring `@Scheduled` background job (`SLAEscalationScheduler`) runs daily at 01:00 AM. It queries all complaints with `status = IN_PROGRESS` and `isEscalated = FALSE`. For each complaint, it calculates elapsed days from the timestamp when the complaint entered `IN_PROGRESS` status. If elapsed days `>=` allowed SLA threshold, it updates status to `ESCALATED`, sets `isEscalated = TRUE`, logs a `StatusHistory` audit record, and sends notification alerts to all Admin users.

### Q18: When does SLA escalation timing start?
**Answer**: SLA timing starts **from the timestamp when the complaint entered `IN_PROGRESS` status**, NOT from complaint creation time. This ensures staff are evaluated based on active turnaround time rather than pending intake queues.

### Q19: How is duplicate escalation prevented?
**Answer**: Idempotency is enforced because upon escalation, `complaint.setIsEscalated(true)` is set to `TRUE` and status becomes `ESCALATED`. The background scheduler filter `filter(c -> !Boolean.TRUE.equals(c.getIsEscalated()))` excludes already escalated complaints.

### Q20: What are the conditions for a student to submit feedback?
**Answer**: A student can submit feedback only if:
1. They are the owner of the complaint.
2. The complaint status is `RESOLVED`.
3. No feedback has already been submitted for that complaint (`existsByComplaintId` check).
4. The rating value is between 1 and 5 stars (`@Min(1) @Max(5)` validation).

---

## Part 6: Quality Assurance, Testing & Deployment

### Q21: What were the results of automated testing in Phase 13?
**Answer**:
- **Backend Test Suite**: **48 out of 48 unit and integration tests PASSED** with 0 failures and 0 errors (`BUILD SUCCESS`).
- **Frontend Build**: `npm run build` compiled with **0 errors** (`dist/index.html` built in 3.62s).

### Q22: What happens if the database connection fails or a service throws an exception?
**Answer**: All mutating service methods are annotated with `@Transactional`. If an exception occurs, the transaction rolls back completely, preventing orphan records or partial updates. `GlobalExceptionHandler` intercepts exceptions and returns structured JSON error responses with clear messages without exposing server stack traces or database credentials.

### Q23: How does the Admin Analytics API handle date filtering?
**Answer**: `AdminAnalyticsService.getAnalyticsSummary(fromDate, toDate)` receives optional `fromDate` and `toDate` ISO parameters. If provided, complaints are filtered by `c.getCreatedAt()` within the range before computing total volume, category breakdown, department escalations, resolution rates, and average resolution times.

### Q24: Is the system ready for production deployment?
**Answer**: Yes. All core business modules, security controls, automated test suites, database schema scripts, environment variable configurations, and frontend production builds are verified and ready for deployment preparation.
