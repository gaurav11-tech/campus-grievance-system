package com.campus.grievance.dto;

import java.time.LocalDateTime;

public class FacultyDto {
    private Long id;
    private String facultyId;
    private String fullName;
    private String email;
    private String category;
    private String phone;
    private Long departmentId;
    private String departmentName;
    private String designation;
    private String assignedArea;
    private String specialization;
    private String shift;
    private String workType;
    private String officeSection;
    private String additionalNotes;
    private Boolean isActive;
    private LocalDateTime createdAt;

    public FacultyDto() {}

    public FacultyDto(Long id, String facultyId, String fullName, String email, String category, String phone,
                      Long departmentId, String departmentName, String designation, String assignedArea,
                      String specialization, String shift, String workType, String officeSection,
                      String additionalNotes, Boolean isActive, LocalDateTime createdAt) {
        this.id = id;
        this.facultyId = facultyId;
        this.fullName = fullName;
        this.email = email;
        this.category = category;
        this.phone = phone;
        this.departmentId = departmentId;
        this.departmentName = departmentName;
        this.designation = designation;
        this.assignedArea = assignedArea;
        this.specialization = specialization;
        this.shift = shift;
        this.workType = workType;
        this.officeSection = officeSection;
        this.additionalNotes = additionalNotes;
        this.isActive = isActive;
        this.createdAt = createdAt;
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

    public Long getDepartmentId() { return departmentId; }
    public void setDepartmentId(Long departmentId) { this.departmentId = departmentId; }

    public String getDepartmentName() { return departmentName; }
    public void setDepartmentName(String departmentName) { this.departmentName = departmentName; }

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

    public static FacultyDtoBuilder builder() {
        return new FacultyDtoBuilder();
    }

    public static class FacultyDtoBuilder {
        private Long id;
        private String facultyId;
        private String fullName;
        private String email;
        private String category;
        private String phone;
        private Long departmentId;
        private String departmentName;
        private String designation;
        private String assignedArea;
        private String specialization;
        private String shift;
        private String workType;
        private String officeSection;
        private String additionalNotes;
        private Boolean isActive;
        private LocalDateTime createdAt;

        public FacultyDtoBuilder id(Long id) { this.id = id; return this; }
        public FacultyDtoBuilder facultyId(String facultyId) { this.facultyId = facultyId; return this; }
        public FacultyDtoBuilder fullName(String fullName) { this.fullName = fullName; return this; }
        public FacultyDtoBuilder email(String email) { this.email = email; return this; }
        public FacultyDtoBuilder category(String category) { this.category = category; return this; }
        public FacultyDtoBuilder phone(String phone) { this.phone = phone; return this; }
        public FacultyDtoBuilder departmentId(Long departmentId) { this.departmentId = departmentId; return this; }
        public FacultyDtoBuilder departmentName(String departmentName) { this.departmentName = departmentName; return this; }
        public FacultyDtoBuilder designation(String designation) { this.designation = designation; return this; }
        public FacultyDtoBuilder assignedArea(String assignedArea) { this.assignedArea = assignedArea; return this; }
        public FacultyDtoBuilder specialization(String specialization) { this.specialization = specialization; return this; }
        public FacultyDtoBuilder shift(String shift) { this.shift = shift; return this; }
        public FacultyDtoBuilder workType(String workType) { this.workType = workType; return this; }
        public FacultyDtoBuilder officeSection(String officeSection) { this.officeSection = officeSection; return this; }
        public FacultyDtoBuilder additionalNotes(String additionalNotes) { this.additionalNotes = additionalNotes; return this; }
        public FacultyDtoBuilder isActive(Boolean isActive) { this.isActive = isActive; return this; }
        public FacultyDtoBuilder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }

        public FacultyDto build() {
            return new FacultyDto(id, facultyId, fullName, email, category, phone, departmentId, departmentName, designation, assignedArea, specialization, shift, workType, officeSection, additionalNotes, isActive, createdAt);
        }
    }
}
