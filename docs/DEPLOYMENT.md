# Deployment & Production Readiness Guide

## 1. System Architecture & Overview

The **Campus Complaint & Grievance Redressal System** is structured as a decoupled, multi-tier full-stack application:

```
+------------------------------------+           +-----------------------------------------+
|     React Single Page App (SPA)    |  HTTPS    |          Spring Boot 3 REST API         |
|   (Vite / Production HTML+JS/CSS)  | --------> |    (Embedded Tomcat, JWT, BCrypt, SLA)   |
| Hosted on Vercel / Netlify / CDN   |   CORS    |  Hosted on Render / Railway / Docker    |
+------------------------------------+           +-----------------------------------------+
                                                                     |
                                                                     | HikariCP JDBC
                                                                     v
                                                 +-----------------------------------------+
                                                 |        MySQL 8.0 Managed Database       |
                                                 |    (Tables, Indexes, Foreign Keys)      |
                                                 |   Hosted on Railway / Aiven / RDS       |
                                                 +-----------------------------------------+
```

---

## 2. Prerequisites & Tools

- **Java JDK 17+** (Eclipse Temurin recommended)
- **Node.js 18+ & npm 9+**
- **MySQL 8.0+** relational database server
- **Maven 3.8+** (or included `./mvnw` wrapper)
- Optional: **Docker & Docker Compose** for containerized deployments

---

## 3. Database Preparation & Manual Initialization

### 3.1 Schema Management Strategy

| Environment | Strategy | Description |
| :--- | :--- | :--- |
| **Development** | `ddl-auto=update` | Automatically creates missing tables and updates column schemas for rapid iteration. |
| **Production** | `ddl-auto=validate` or `none` | Disables automated schema mutations. Database schema must be created and migrated explicitly using version-controlled scripts (`database/schema.sql`). |

### 3.2 Database Initialization Steps

1. **Create Database**:
   ```sql
   CREATE DATABASE IF NOT EXISTS campus_grievance_db 
   CHARACTER SET utf8mb4 
   COLLATE utf8mb4_unicode_ci;
   ```

2. **Execute Schema Script**:
   Import `database/schema.sql` to establish tables, primary keys, foreign keys, enums, and indexes.
   ```bash
   mysql -u <username> -p campus_grievance_db < database/schema.sql
   ```

3. **Execute Seed Data Script**:
   Import `database/seed.sql` to populate required departments, grievance categories, default SLAs, and initial admin/staff users.
   ```bash
   mysql -u <username> -p campus_grievance_db < database/seed.sql
   ```

> [!IMPORTANT]
> **Production Security Note**: Change default passwords (`Password@123`) for administrative and staff accounts immediately after seeding the database in a live environment.

---

## 4. Environment Variables Reference

### 4.1 Backend Environment Variables (`backend/.env`)

| Variable | Recommended Production Value | Description |
| :--- | :--- | :--- |
| `DB_URL` | `jdbc:mysql://<db-host>:3306/<db-name>?useSSL=true` | JDBC Connection URL to managed MySQL |
| `DB_USERNAME` | `<production_db_user>` | Database connection user |
| `DB_PASSWORD` | `<production_db_password>` | Database connection password |
| `JWT_SECRET` | 64-character random hex string | HMAC-SHA256 secret key for signing JWTs |
| `JWT_EXPIRATION` | `86400000` (24 Hours) | Token validity in milliseconds |
| `ALLOWED_ORIGINS` | `https://your-app.vercel.app` | Comma-separated CORS allowed origin domains |
| `UPLOAD_DIR` | `uploads/complaints` or cloud path | Path for complaint attachment storage |
| `SLA_DEFAULT_DAYS` | `5` | Default resolution threshold in days |

### 4.2 Frontend Environment Variables (`frontend/.env`)

| Variable | Recommended Production Value | Description |
| :--- | :--- | :--- |
| `VITE_API_BASE_URL` | `https://your-backend.onrender.com/api` | Base HTTP REST API URL of deployed backend |

---

## 5. Backend Packaging & Local Execution

### 5.1 Run Tests
```bash
cd backend
./mvnw clean test
```

### 5.2 Build Production Package
```bash
./mvnw clean package -DskipTests
```
Generates executable JAR: `backend/target/campus-grievance-backend-1.0.0.jar`.

### 5.3 Run Production Packaged Backend
```bash
export DB_URL="jdbc:mysql://localhost:3306/campus_grievance_db?useSSL=false&serverTimezone=UTC"
export DB_USERNAME="root"
export DB_PASSWORD="your_secure_password"
export JWT_SECRET="404E635266556A586E3272357538782F413F4428472B4B6250655368566D5970"
export ALLOWED_ORIGINS="http://localhost:5173,https://your-app.vercel.app"

java -jar target/campus-grievance-backend-1.0.0.jar
```

---

## 6. Frontend Build & Static Deployment

### 6.1 Install Dependencies & Build
```bash
cd frontend
npm install
npm run build
```
Generates optimized static web production assets inside `frontend/dist/`.

### 6.2 Local Production Preview
```bash
npm run preview
```

---

## 7. Cloud Hosting Deployment Instructions

### Option A: Frontend Deployment (Vercel / Netlify)

1. Connect Git repository to **Vercel** or **Netlify**.
2. Set Root Directory: `frontend`
3. Set Build Command: `npm run build`
4. Set Output Directory: `dist`
5. Configure Environment Variable:
   - `VITE_API_BASE_URL` = `https://<your-backend-domain>/api`
6. Deploy project.

### Option B: Backend Deployment (Render / Railway / Docker)

1. Create a Web Service on **Render** or **Railway**.
2. Connect Git repository and specify Root Directory: `backend`.
3. Set Environment to Java 17 / Docker.
4. Set Build Command: `./mvnw clean package -DskipTests`
5. Set Start Command: `java -jar target/campus-grievance-backend-1.0.0.jar`
6. Configure environment variables (`DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET`, `ALLOWED_ORIGINS`).
7. Deploy service and copy the public HTTPS URL.

### Option C: Database Deployment (Railway / Aiven / AWS RDS)

1. Provision a MySQL 8.0 database instance on Railway, Aiven, or AWS RDS.
2. Record hostname, port, database name, username, and password.
3. Execute `database/schema.sql` and `database/seed.sql` on the managed MySQL instance.

---

## 8. Critical Production Considerations

### 8.1 CORS Security Policy
- Development allows `http://localhost:5173` and wildcard origin patterns.
- Production MUST restrict origins via `ALLOWED_ORIGINS` environment variable to match the deployed frontend origin (e.g., `https://campus-grievance.vercel.app`).
- Avoid configuring `Access-Control-Allow-Origin: *` alongside `allowCredentials(true)`.

### 8.2 File Storage & Persistence
- Current implementation stores uploaded complaint photo attachments on local backend filesystem (`UPLOAD_DIR=uploads/complaints`).
- **Limitation on Ephemeral Hosts**: Cloud container services (e.g., free Render instances) have ephemeral filesystems. Restarting instances will wipe locally stored uploaded files unless persistent volume mounts are configured.
- **Production Recommendation**: For multi-node cloud deployments, integrate cloud object storage (e.g., AWS S3, Cloudinary, or Google Cloud Storage).

### 8.3 Scheduler Configuration & Multi-Instance Safety
- SLA Escalation background job runs daily at midnight (`@Scheduled(cron = "0 0 0 * * ?")`).
- **Single-Instance Assumption**: The scheduler relies on in-memory `@EnableScheduling`.
- **Production Warning**: In a horizontally scaled multi-instance deployment (e.g., 3 backend containers), multiple instances could fire the scheduler simultaneously. For multi-node deployments, implement distributed locking (e.g., ShedLock or Redis lock) to avoid redundant DB queries.

### 8.4 Health Check Endpoint
- Path: `GET /api/health`
- Returns HTTP 200 OK with JSON payload: `{"status": "UP", "service": "Campus Complaint & Grievance Redressal Backend", "timestamp": "..."}`.
- **Note**: The health check endpoint verifies API container responsiveness and uptime. It does not perform a live SQL query on the database pool.

---

## 9. Production Security Checklist

- [x] All development secrets removed from codebase and mapped to environment variables (`${DB_PASSWORD}`, `${JWT_SECRET}`).
- [x] Production `.env.example` templates created for backend and frontend.
- [x] `.gitignore` excludes `.env`, `*.env.local`, build artifacts, and uploaded media files.
- [x] Passwords stored securely using BCrypt hashing (`$2a$10$...`).
- [x] JWT tokens signed using HMAC-SHA256 with expiration enforcing stateless auth.
- [x] Role-Based Access Control (RBAC) enforced across endpoints (`STUDENT`, `STAFF`, `ADMIN`).
- [x] CORS allowed origins configurable per deployment environment.
- [x] Input validation enforced on DTO payloads using Jakarta Validation annotations.
- [x] Sensitive stack traces and SQL query details hidden from client error responses.

---

## 10. Deployment Verification Status

| Deployment Tier | Status | Verification Detail |
| :--- | :--- | :--- |
| **Local Production Build** | **VERIFIED** | `./mvnw clean package` succeeded. JAR started locally with environment variables. `GET /api/health`, `/api/auth/register`, and `/api/auth/login` verified. `npm run build` succeeded. |
| **Hosted Cloud Deployment** | **NOT VERIFIED** | No external cloud hosting accounts (Vercel/Render/Railway) were provisioned during this phase. Deployment instructions and environment configuration are fully prepared for cloud deployment. |
