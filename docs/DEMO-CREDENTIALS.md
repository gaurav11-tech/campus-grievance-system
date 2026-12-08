# Campus Complaint & Grievance Redressal System
## Demo Accounts & Daily Testing Credentials

> [!WARNING]
> **DEMO / DEVELOPMENT CREDENTIALS ONLY**  
> These credentials and default passwords are for local development, QA testing, and demo evaluations.  
> **DO NOT USE THESE PASSWORDS IN PRODUCTION.**

---

## 1. Student Demo Accounts (5 Users)

All student accounts have the role `STUDENT`. Password for all accounts: **`Student@123`**

| Full Name | Email Address | Default Password | Student ID | Testing Focus |
| :--- | :--- | :--- | :--- | :--- |
| **Rahul Sharma** | `rahul.demo@campus.edu` | `Student@123` | STU-DEMO-001 | Hostel complaints (`ASSIGNED`, `IN_PROGRESS`) |
| **Priya Patel** | `priya.demo@campus.edu` | `Student@123` | STU-DEMO-002 | Academic complaints & SLA escalation test case |
| **Amit Shah** | `amit.demo@campus.edu` | `Student@123` | STU-DEMO-003 | Infrastructure complaints & unrated resolved ticket |
| **Neha Joshi** | `neha.demo@campus.edu` | `Student@123` | STU-DEMO-004 | Mess complaints (`RESOLVED` with feedback) |
| **Rohan Mehta** | `rohan.demo@campus.edu` | `Student@123` | STU-DEMO-005 | General Admin & Urgent complaints |

---

## 2. Department Staff Demo Accounts (5 Department Officers)

All staff accounts have the role `STAFF` and are isolated to their specific department. Password for all staff accounts: **`Staff@123`**

| Staff Officer Name | Email Address | Default Password | Department Assigned | Accessible Complaints |
| :--- | :--- | :--- | :--- | :--- |
| **Hostel Staff** | `staff.hostel.demo@campus.edu` | `Staff@123` | Hostel Department | Hostel room & facility tickets |
| **Academic Staff** | `staff.academic.demo@campus.edu` | `Staff@123` | Academic Department | Exam, portal & grading tickets |
| **Infrastructure Staff** | `staff.infrastructure.demo@campus.edu` | `Staff@123` | Infrastructure Department | Projector, Wi-Fi & lights tickets |
| **Mess Staff** | `staff.mess.demo@campus.edu` | `Staff@123` | Mess Department | Food quality & mess timing tickets |
| **General Staff** | `staff.general.demo@campus.edu` | `Staff@123` | General Administration | ID cards & general campus tickets |

---

## 3. System Administrator Account

Full system administration privileges, global analytics, SLA escalation control, and user management. Password: **`Admin@123`**

| Name | Email Address | Default Password | Role | Features Available |
| :--- | :--- | :--- | :--- | :--- |
| **System Admin** | `admin.demo@campus.edu` | `Admin@123` | `ADMIN` | Full analytics, all complaints, SLA triggers, users |

---

## 4. Legacy Seed Accounts (Pre-Existing)

Password for all pre-existing seed accounts: **`Password@123`**

- **Admin**: `admin@campus.edu`
- **Hostel Staff**: `staff.hostel@campus.edu`
- **Mess Staff**: `staff.mess@campus.edu`
- **Academic Staff**: `staff.academic@campus.edu`
- **Infra Staff**: `staff.infra@campus.edu`
- **Students**: `alex.student@campus.edu`, `sarah.student@campus.edu`, `michael.student@campus.edu`

---

## 5. Daily Testing Workflow in Chrome

1. **Student Workflow**:
   - Log in as `rahul.demo@campus.edu` / `Student@123`
   - Open **My Complaints** to view ticket status
   - Click **Submit Complaint** to create a new ticket (auto-routed)
   - Log in as `amit.demo@campus.edu` / `Student@123` and open complaint `CG-202609-1008` (Damaged Classroom Chair) to submit a 5-star rating feedback.

2. **Staff Workflow**:
   - Log in as `staff.infrastructure.demo@campus.edu` / `Staff@123`
   - Open **Staff Department Dashboard** (only Infrastructure tickets visible)
   - Process `CG-202609-1006` from `IN_PROGRESS` to `RESOLVED` with remarks.

3. **Admin Workflow**:
   - Log in as `admin.demo@campus.edu` / `Admin@123`
   - Inspect total complaint counters, category distribution, and department charts
   - Open **Escalated Complaints** to view SLA breach ticket `CG-202609-1004`.
