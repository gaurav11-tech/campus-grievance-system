package com.campus.grievance.dto;

import com.campus.grievance.entity.Role;
import java.time.LocalDateTime;

public class UserDto {
    private Long id;
    private String fullName;
    private String email;
    private Role role;
    private String studentId;
    private Long departmentId;
    private String departmentName;
    private LocalDateTime createdAt;
    private Boolean isActive;
    private Boolean emailVerified;

    public UserDto() {}

    public UserDto(Long id, String fullName, String email, Role role, String studentId, Long departmentId, String departmentName, LocalDateTime createdAt) {
        this(id, fullName, email, role, studentId, departmentId, departmentName, createdAt, Boolean.TRUE, Boolean.TRUE);
    }

    public UserDto(Long id, String fullName, String email, Role role, String studentId, Long departmentId, String departmentName, LocalDateTime createdAt, Boolean isActive) {
        this(id, fullName, email, role, studentId, departmentId, departmentName, createdAt, isActive, Boolean.TRUE);
    }

    public UserDto(Long id, String fullName, String email, Role role, String studentId, Long departmentId, String departmentName, LocalDateTime createdAt, Boolean isActive, Boolean emailVerified) {
        this.id = id;
        this.fullName = fullName;
        this.email = email;
        this.role = role;
        this.studentId = studentId;
        this.departmentId = departmentId;
        this.departmentName = departmentName;
        this.createdAt = createdAt;
        this.isActive = isActive != null ? isActive : Boolean.TRUE;
        this.emailVerified = emailVerified != null ? emailVerified : Boolean.FALSE;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }

    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }

    public Long getDepartmentId() { return departmentId; }
    public void setDepartmentId(Long departmentId) { this.departmentId = departmentId; }

    public String getDepartmentName() { return departmentName; }
    public void setDepartmentName(String departmentName) { this.departmentName = departmentName; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive != null ? isActive : Boolean.TRUE; }

    public Boolean getEmailVerified() { return emailVerified; }
    public void setEmailVerified(Boolean emailVerified) { this.emailVerified = emailVerified != null ? emailVerified : Boolean.FALSE; }

    public static UserDtoBuilder builder() {
        return new UserDtoBuilder();
    }

    public static class UserDtoBuilder {
        private Long id;
        private String fullName;
        private String email;
        private Role role;
        private String studentId;
        private Long departmentId;
        private String departmentName;
        private LocalDateTime createdAt;
        private Boolean isActive = Boolean.TRUE;
        private Boolean emailVerified = Boolean.TRUE;

        public UserDtoBuilder id(Long id) { this.id = id; return this; }
        public UserDtoBuilder fullName(String fullName) { this.fullName = fullName; return this; }
        public UserDtoBuilder email(String email) { this.email = email; return this; }
        public UserDtoBuilder role(Role role) { this.role = role; return this; }
        public UserDtoBuilder studentId(String studentId) { this.studentId = studentId; return this; }
        public UserDtoBuilder departmentId(Long departmentId) { this.departmentId = departmentId; return this; }
        public UserDtoBuilder departmentName(String departmentName) { this.departmentName = departmentName; return this; }
        public UserDtoBuilder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }
        public UserDtoBuilder isActive(Boolean isActive) { this.isActive = isActive; return this; }
        public UserDtoBuilder emailVerified(Boolean emailVerified) { this.emailVerified = emailVerified; return this; }

        public UserDto build() {
            return new UserDto(id, fullName, email, role, studentId, departmentId, departmentName, createdAt,
                    isActive != null ? isActive : Boolean.TRUE,
                    emailVerified != null ? emailVerified : Boolean.FALSE);
        }
    }
}
