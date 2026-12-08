package com.campus.grievance.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "faculty")
public class Faculty {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "faculty_id", nullable = false, unique = true, length = 50)
    private String facultyId;

    @Column(name = "full_name", nullable = false, length = 100)
    private String fullName;

    @Column(nullable = false, unique = true, length = 120)
    private String email;

    @Column(name = "category", nullable = false, length = 50)
    private String category = "Academic / Faculty";

    @Column(name = "phone", length = 30)
    private String phone;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "department_id", nullable = false)
    private Department department;

    @Column(nullable = false, length = 100)
    private String designation;

    @Column(name = "assigned_area", length = 150)
    private String assignedArea;

    @Column(name = "specialization", length = 150)
    private String specialization;

    @Column(name = "shift", length = 50)
    private String shift;

    @Column(name = "work_type", length = 50)
    private String workType;

    @Column(name = "office_section", length = 100)
    private String officeSection;

    @Column(name = "additional_notes", columnDefinition = "TEXT")
    private String additionalNotes;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public Faculty() {}

    public Faculty(Long id, String facultyId, String fullName, String email, String category, String phone,
                   Department department, String designation, String assignedArea, String specialization,
                   String shift, String workType, String officeSection, String additionalNotes,
                   Boolean isActive, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.facultyId = facultyId;
        this.fullName = fullName;
        this.email = email;
        this.category = category != null ? category : "Academic / Faculty";
        this.phone = phone;
        this.department = department;
        this.designation = designation;
        this.assignedArea = assignedArea;
        this.specialization = specialization;
        this.shift = shift;
        this.workType = workType;
        this.officeSection = officeSection;
        this.additionalNotes = additionalNotes;
        this.isActive = isActive != null ? isActive : true;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Faculty(Long id, String facultyId, String fullName, String email, Department department, String designation, Boolean isActive, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this(id, facultyId, fullName, email, "Academic / Faculty", null, department, designation, null, null, null, null, null, null, isActive, createdAt, updatedAt);
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        if (this.category == null) {
            this.category = "Academic / Faculty";
        }
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getFacultyId() { return facultyId; }
    public void setFacultyId(String facultyId) { this.facultyId = facultyId; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public Department getDepartment() { return department; }
    public void setDepartment(Department department) { this.department = department; }

    public String getDesignation() { return designation; }
    public void setDesignation(String designation) { this.designation = designation; }

    public String getAssignedArea() { return assignedArea; }
    public void setAssignedArea(String assignedArea) { this.assignedArea = assignedArea; }

    public String getSpecialization() { return specialization; }
    public void setSpecialization(String specialization) { this.specialization = specialization; }

    public String getShift() { return shift; }
    public void setShift(String shift) { this.shift = shift; }

    public String getWorkType() { return workType; }
    public void setWorkType(String workType) { this.workType = workType; }

    public String getOfficeSection() { return officeSection; }
    public void setOfficeSection(String officeSection) { this.officeSection = officeSection; }

    public String getAdditionalNotes() { return additionalNotes; }
    public void setAdditionalNotes(String additionalNotes) { this.additionalNotes = additionalNotes; }

    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public static FacultyBuilder builder() {
        return new FacultyBuilder();
    }

    public static class FacultyBuilder {
        private Long id;
        private String facultyId;
        private String fullName;
        private String email;
        private String category = "Academic / Faculty";
        private String phone;
        private Department department;
        private String designation;
        private String assignedArea;
        private String specialization;
        private String shift;
        private String workType;
        private String officeSection;
        private String additionalNotes;
        private Boolean isActive = true;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        public FacultyBuilder id(Long id) { this.id = id; return this; }
        public FacultyBuilder facultyId(String facultyId) { this.facultyId = facultyId; return this; }
        public FacultyBuilder fullName(String fullName) { this.fullName = fullName; return this; }
        public FacultyBuilder email(String email) { this.email = email; return this; }
        public FacultyBuilder category(String category) { this.category = category; return this; }
        public FacultyBuilder phone(String phone) { this.phone = phone; return this; }
        public FacultyBuilder department(Department department) { this.department = department; return this; }
        public FacultyBuilder designation(String designation) { this.designation = designation; return this; }
        public FacultyBuilder assignedArea(String assignedArea) { this.assignedArea = assignedArea; return this; }
        public FacultyBuilder specialization(String specialization) { this.specialization = specialization; return this; }
        public FacultyBuilder shift(String shift) { this.shift = shift; return this; }
        public FacultyBuilder workType(String workType) { this.workType = workType; return this; }
        public FacultyBuilder officeSection(String officeSection) { this.officeSection = officeSection; return this; }
        public FacultyBuilder additionalNotes(String additionalNotes) { this.additionalNotes = additionalNotes; return this; }
        public FacultyBuilder isActive(Boolean isActive) { this.isActive = isActive; return this; }
        public FacultyBuilder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }
        public FacultyBuilder updatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; return this; }

        public Faculty build() {
            return new Faculty(id, facultyId, fullName, email, category, phone, department, designation,
                    assignedArea, specialization, shift, workType, officeSection, additionalNotes, isActive, createdAt, updatedAt);
        }
    }
}
