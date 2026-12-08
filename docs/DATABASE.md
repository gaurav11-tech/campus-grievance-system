# Database Schema & Relational Model Specification

This document details the relational database design, entities, foreign keys, indexes, and constraints for the **Campus Grievance System** (`campus_grievance_db`).

---

## Entity Relationship Overview

```
USERS (1) ───────────< (N) COMPLAINTS
DEPARTMENTS (1) ─────< (N) USERS (Staff)
DEPARTMENTS (1) ─────< (N) COMPLAINTS (Assigned Dept)
COMPLAINT_CATEGORIES (1) ──< (N) COMPLAINTS
COMPLAINT_CATEGORIES (N) ─── (1) DEPARTMENTS (Default Dept)
COMPLAINTS (1) ──────< (N) STATUS_HISTORY
COMPLAINTS (1) ─────────── (1) FEEDBACK
USERS (1) ───────────< (N) NOTIFICATIONS
```

---

## 1. Table Definitions

### Table: `users`
Stores user accounts for Students, Staff, and Administrators.
- `id` (BIGINT, PK, AUTO_INCREMENT)
- `full_name` (VARCHAR(100), NOT NULL)
- `email` (VARCHAR(120), UNIQUE, NOT NULL)
- `password` (VARCHAR(255), NOT NULL) - BCrypt hashed
- `role` (VARCHAR(20), NOT NULL) - Enum: `STUDENT`, `STAFF`, `ADMIN`
- `student_id` (VARCHAR(50), NULLABLE) - Student roll/ID number
- `department_id` (BIGINT, FK -> `departments.id`, NULLABLE) - Staff assigned department
- `created_at` (DATETIME, DEFAULT CURRENT_TIMESTAMP)

### Table: `departments`
Stores institutional departments handling complaints.
- `id` (BIGINT, PK, AUTO_INCREMENT)
- `name` (VARCHAR(100), UNIQUE, NOT NULL) - e.g. Hostel, Mess, Academic, Infrastructure, General Administration
- `description` (VARCHAR(255))
- `contact_email` (VARCHAR(120))
- `created_at` (DATETIME, DEFAULT CURRENT_TIMESTAMP)

### Table: `complaint_categories`
Stores grievance categories with category-to-department routing rules.
- `id` (BIGINT, PK, AUTO_INCREMENT)
- `name` (VARCHAR(50), UNIQUE, NOT NULL) - `HOSTEL`, `MESS`, `ACADEMIC`, `INFRASTRUCTURE`, `OTHER`
- `description` (VARCHAR(255))
- `default_department_id` (BIGINT, FK -> `departments.id`, NOT NULL)
- `default_sla_days` (INT, DEFAULT 5, NOT NULL)

### Table: `complaints`
Core grievance repository.
- `id` (BIGINT, PK, AUTO_INCREMENT)
- `ticket_number` (VARCHAR(30), UNIQUE, NOT NULL) - Format: `CG-YYYYMM-XXXX`
- `student_id` (BIGINT, FK -> `users.id`, NOT NULL)
- `category_id` (BIGINT, FK -> `complaint_categories.id`, NOT NULL)
- `department_id` (BIGINT, FK -> `departments.id`, NOT NULL)
- `title` (VARCHAR(150), NOT NULL)
- `description` (TEXT, NOT NULL)
- `attachment_url` (VARCHAR(255), NULLABLE)
- `priority` (VARCHAR(20), DEFAULT 'MEDIUM') - Enum: `LOW`, `MEDIUM`, `HIGH`, `URGENT`
- `status` (VARCHAR(30), DEFAULT 'RAISED', NOT NULL) - Enum: `RAISED`, `ASSIGNED`, `IN_PROGRESS`, `RESOLVED`, `ESCALATED`, `CONFIRMED_RESOLVED`, `REOPEN_REQUESTED`, `REOPENED`
- `resolution_remarks` (TEXT, NULLABLE)
- `resolved_at` (DATETIME, NULLABLE)
- `is_escalated` (BOOLEAN, DEFAULT FALSE)
- `escalated_at` (DATETIME, NULLABLE)
- `created_at` (DATETIME, DEFAULT CURRENT_TIMESTAMP)
- `updated_at` (DATETIME, DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP)

### Table: `status_history`
Immutable audit trail recording every status change.
- `id` (BIGINT, PK, AUTO_INCREMENT)
- `complaint_id` (BIGINT, FK -> `complaints.id`, NOT NULL)
- `previous_status` (VARCHAR(30), NULLABLE)
- `new_status` (VARCHAR(30), NOT NULL)
- `changed_by_user_id` (BIGINT, FK -> `users.id`, NOT NULL)
- `remarks` (TEXT, NULLABLE)
- `created_at` (DATETIME, DEFAULT CURRENT_TIMESTAMP)

### Table: `feedback`
Post-resolution rating and qualitative comments.
- `id` (BIGINT, PK, AUTO_INCREMENT)
- `complaint_id` (BIGINT, FK -> `complaints.id`, UNIQUE, NOT NULL)
- `student_id` (BIGINT, FK -> `users.id`, NOT NULL)
- `rating` (INT, CHECK (rating >= 1 AND rating <= 5), NOT NULL)
- `comments` (TEXT)
- `created_at` (DATETIME, DEFAULT CURRENT_TIMESTAMP)

### Table: `notifications`
In-app notification events.
- `id` (BIGINT, PK, AUTO_INCREMENT)
- `user_id` (BIGINT, FK -> `users.id`, NOT NULL)
- `title` (VARCHAR(100), NOT NULL)
- `message` (TEXT, NOT NULL)
- `reference_id` (BIGINT, NULLABLE)
- `is_read` (BOOLEAN, DEFAULT FALSE)
- `created_at` (DATETIME, DEFAULT CURRENT_TIMESTAMP)
