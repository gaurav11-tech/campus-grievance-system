# Security Architecture & Vulnerability Mitigation Specifications

This document presents the complete security design, cryptographic standards, authorization matrices, and vulnerability mitigations enforced across the **Campus Grievance System**.

---

## 1. Authentication Architecture

### Account Registration & Password Hashing
- **Password Encoder**: BCrypt Password Hashing (`BCryptPasswordEncoder`, strength factor 10).
- **Security Guarantee**: Raw passwords are never stored in plaintext, logged, printed in stack traces, or included in outgoing JSON DTOs.
- **Duplicate Prevention**: Registration verifies email uniqueness (`userRepository.existsByEmail(email)`). Duplicate registration attempts return `HTTP 409 Conflict`.

### Stateless JWT Authentication
- **Token Generation**: HMAC-SHA256 signed JSON Web Tokens (`jjwt` 0.11.5).
- **Claims Payload**: Contains user `sub` (email), `role` claim (`ROLE_STUDENT`, `ROLE_STAFF`, `ROLE_ADMIN`), issuing timestamp, and expiration timestamp.
- **Filter**: `JwtAuthFilter` intercepts incoming HTTP requests, extracts the Bearer token from the `Authorization` header (`Authorization: Bearer <token>`), validates signature and expiry, and populates Spring `SecurityContextHolder`.

---

## 2. Role-Based Access Control (RBAC)

Spring Security enforces method-level authorization (`@EnableMethodSecurity` and `@PreAuthorize` annotations):

| Resource / Endpoint | Restricted Roles | Authorization Rule |
| :--- | :--- | :--- |
| `POST /api/student/complaints` | `STUDENT` | `@PreAuthorize("hasRole('STUDENT')")` |
| `GET /api/student/complaints` | `STUDENT` | `@PreAuthorize("hasRole('STUDENT')")` |
| `POST /api/student/complaints/{id}/feedback` | `STUDENT` | `@PreAuthorize("hasRole('STUDENT')")` |
| `GET /api/staff/complaints` | `STAFF`, `ADMIN` | `@PreAuthorize("hasAnyRole('STAFF', 'ADMIN')")` |
| `PUT /api/staff/complaints/{id}/status` | `STAFF`, `ADMIN` | `@PreAuthorize("hasAnyRole('STAFF', 'ADMIN')")` |
| `GET /api/admin/**` | `ADMIN` | `@PreAuthorize("hasRole('ADMIN')")` |
| `POST /api/admin/escalate-now` | `ADMIN` | `@PreAuthorize("hasRole('ADMIN')")` |

---

## 3. IDOR (Insecure Direct Object Reference) Protection

To prevent IDOR attacks where a user manipulates an ID parameter (e.g. `GET /api/complaints/10`), the backend enforces strict data isolation checks in `ComplaintService.validateUserAccess()`:

```java
private void validateUserAccess(Complaint complaint, User user) {
    if (user.getRole() == Role.ADMIN) {
        return; // Admins have system-wide read access
    }
    if (user.getRole() == Role.STUDENT && !complaint.getStudent().getId().equals(user.getId())) {
        throw new UnauthorizedException("You are not authorized to access this complaint");
    }
    if (user.getRole() == Role.STAFF) {
        if (user.getDepartment() == null || !complaint.getDepartment().getId().equals(user.getDepartment().getId())) {
            throw new UnauthorizedException("Staff can only access complaints belonging to their assigned department");
        }
    }
}
```
If Student B attempts to query, view history, or submit feedback for Student A's complaint, the request throws `UnauthorizedException` and returns `403 Forbidden`.

---

## 4. File Upload & Path Traversal Mitigations

File uploads (`FileStorageService`) enforce strict security controls:
1. **File Size Capping**: Max 5MB size limit (`file.getSize() > 5 * 1024 * 1024` throws `BusinessRuleViolationException`).
2. **Extension Whitelist**: Only `.jpg`, `.jpeg`, `.png`, `.webp`, `.pdf`, `.doc`, `.docx` extensions permitted.
3. **Executable Rejection**: Executable or server-side script files (`.exe`, `.php`, `.jsp`, `.sh`, `.bat`, `.js`) are strictly rejected.
4. **Path Traversal Protection**: Filenames containing path traversal sequences (`..`, `/`, `\`) are stripped via `StringUtils.cleanPath()` and rejected if sequence remains (`originalFileName.contains("..")`).
5. **UUID Renaming**: Stored files are renamed using randomly generated UUIDs (`UUID.randomUUID().toString() + extension`), preventing filename collision and direct path guessing.

---

## 5. XSS Escaping & Safe React Rendering

- **React JSX Escaping**: All user-generated content (complaint titles, descriptions, resolution remarks, feedback comments, notification text) is rendered using standard React JSX syntax (`{title}`). React automatically escapes HTML entities prior to rendering.
- **Zero Dangerous Injection**: Audited codebase confirms zero occurrences of `dangerouslySetInnerHTML`.

---

## 6. Secrets & Environment Management

- Database credentials (`DB_USERNAME`, `DB_PASSWORD`) and JWT signing keys (`JWT_SECRET`) are configured via environment variables.
- Production secrets are never committed to version control. Placeholder values are documented in `.env.example`.

---

## 7. Known Development Consideration
- **Token Storage**: In the current development implementation, JWT tokens are stored client-side in `localStorage` for SPA stateless authentication. In future production hardening, HttpOnly SameSite cookies can be configured if cross-site request protection policies require it.
