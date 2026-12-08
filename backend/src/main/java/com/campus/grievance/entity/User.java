package com.campus.grievance.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "full_name", nullable = false, length = 100)
    private String fullName;

    @Column(nullable = false, unique = true, length = 120)
    private String email;

    @Column(nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role;

    @Column(name = "student_id", length = 50)
    private String studentId;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "department_id")
    private Department department;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "is_active", nullable = false, columnDefinition = "boolean default true")
    private Boolean isActive = Boolean.TRUE;

    @Column(name = "email_verified", nullable = false, columnDefinition = "boolean default true")
    private Boolean emailVerified = Boolean.TRUE;

    @Column(name = "password_changed_at")
    private LocalDateTime passwordChangedAt;

    public User() {
        this.isActive = Boolean.TRUE;
        this.emailVerified = Boolean.TRUE;
    }

    public User(Long id, String fullName, String email, String password, Role role, String studentId, Department department, LocalDateTime createdAt) {
        this(id, fullName, email, password, role, studentId, department, createdAt, Boolean.TRUE, Boolean.TRUE, null);
    }

    public User(Long id, String fullName, String email, String password, Role role, String studentId, Department department, LocalDateTime createdAt, Boolean isActive) {
        this(id, fullName, email, password, role, studentId, department, createdAt, isActive, Boolean.TRUE, null);
    }

    public User(Long id, String fullName, String email, String password, Role role, String studentId, Department department, LocalDateTime createdAt, Boolean isActive, Boolean emailVerified, LocalDateTime passwordChangedAt) {
        this.id = id;
        this.fullName = fullName;
        this.email = email;
        this.password = password;
        this.role = role;
        this.studentId = studentId;
        this.department = department;
        this.createdAt = createdAt;
        this.isActive = isActive != null ? isActive : Boolean.TRUE;
        this.emailVerified = emailVerified != null ? emailVerified : Boolean.TRUE;
        this.passwordChangedAt = passwordChangedAt;
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        if (this.isActive == null) {
            this.isActive = Boolean.TRUE;
        }
        if (this.emailVerified == null) {
            this.emailVerified = Boolean.TRUE;
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }

    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }

    public Department getDepartment() { return department; }
    public void setDepartment(Department department) { this.department = department; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive != null ? isActive : Boolean.TRUE; }

    public Boolean getEmailVerified() { return emailVerified; }
    public void setEmailVerified(Boolean emailVerified) { this.emailVerified = emailVerified != null ? emailVerified : Boolean.TRUE; }

    public LocalDateTime getPasswordChangedAt() { return passwordChangedAt; }
    public void setPasswordChangedAt(LocalDateTime passwordChangedAt) { this.passwordChangedAt = passwordChangedAt; }

    public static UserBuilder builder() {
        return new UserBuilder();
    }

    public static class UserBuilder {
        private Long id;
        private String fullName;
        private String email;
        private String password;
        private Role role;
        private String studentId;
        private Department department;
        private LocalDateTime createdAt;
        private Boolean isActive = Boolean.TRUE;
        private Boolean emailVerified = Boolean.TRUE;
        private LocalDateTime passwordChangedAt;

        public UserBuilder id(Long id) { this.id = id; return this; }
        public UserBuilder fullName(String fullName) { this.fullName = fullName; return this; }
        public UserBuilder email(String email) { this.email = email; return this; }
        public UserBuilder password(String password) { this.password = password; return this; }
        public UserBuilder role(Role role) { this.role = role; return this; }
        public UserBuilder studentId(String studentId) { this.studentId = studentId; return this; }
        public UserBuilder department(Department department) { this.department = department; return this; }
        public UserBuilder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }
        public UserBuilder isActive(Boolean isActive) { this.isActive = isActive; return this; }
        public UserBuilder emailVerified(Boolean emailVerified) { this.emailVerified = emailVerified; return this; }
        public UserBuilder passwordChangedAt(LocalDateTime passwordChangedAt) { this.passwordChangedAt = passwordChangedAt; return this; }

        public User build() {
            return new User(id, fullName, email, password, role, studentId, department, createdAt,
                    isActive != null ? isActive : Boolean.TRUE,
                    emailVerified != null ? emailVerified : Boolean.TRUE,
                    passwordChangedAt);
        }
    }
}
