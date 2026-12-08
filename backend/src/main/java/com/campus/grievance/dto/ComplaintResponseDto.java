package com.campus.grievance.dto;

import com.campus.grievance.entity.Priority;
import com.campus.grievance.entity.Status;
import java.time.LocalDateTime;

public class ComplaintResponseDto {
    private Long id;
    private String ticketNumber;
    private Long studentId;
    private String studentName;
    private String studentEmail;
    private Long categoryId;
    private String categoryName;
    private Long departmentId;
    private String departmentName;
    private String title;
    private String description;
    private String attachmentUrl;
    private Priority priority;
    private Status status;
    private String resolutionRemarks;
    private LocalDateTime resolvedAt;
    private Boolean isEscalated;
    private LocalDateTime escalatedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private FeedbackDto feedback;
    private Long facultyId;
    private String facultyName;
    private String facultyCode;
    private String facultyDesignation;
    private String facultyEmail;
    private String subtype;
    private Integer cycleNumber = 1;
    private Integer reopenCount = 0;
    private String reopenReason;

    public ComplaintResponseDto() {}

    public ComplaintResponseDto(Long id, String ticketNumber, Long studentId, String studentName, String studentEmail,
                                Long categoryId, String categoryName, Long departmentId, String departmentName,
                                String title, String description, String attachmentUrl, Priority priority, Status status,
                                String resolutionRemarks, LocalDateTime resolvedAt, Boolean isEscalated,
                                LocalDateTime escalatedAt, LocalDateTime createdAt, LocalDateTime updatedAt, FeedbackDto feedback,
                                Long facultyId, String facultyName, String facultyCode, String facultyDesignation, String facultyEmail,
                                String subtype, Integer cycleNumber, Integer reopenCount, String reopenReason) {
        this.id = id;
        this.ticketNumber = ticketNumber;
        this.studentId = studentId;
        this.studentName = studentName;
        this.studentEmail = studentEmail;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.departmentId = departmentId;
        this.departmentName = departmentName;
        this.title = title;
        this.description = description;
        this.attachmentUrl = attachmentUrl;
        this.priority = priority;
        this.status = status;
        this.resolutionRemarks = resolutionRemarks;
        this.resolvedAt = resolvedAt;
        this.isEscalated = isEscalated;
        this.escalatedAt = escalatedAt;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.feedback = feedback;
        this.facultyId = facultyId;
        this.facultyName = facultyName;
        this.facultyCode = facultyCode;
        this.facultyDesignation = facultyDesignation;
        this.facultyEmail = facultyEmail;
        this.subtype = subtype;
        this.cycleNumber = cycleNumber != null ? cycleNumber : 1;
        this.reopenCount = reopenCount != null ? reopenCount : 0;
        this.reopenReason = reopenReason;
    }

    public ComplaintResponseDto(Long id, String ticketNumber, Long studentId, String studentName, String studentEmail,
                                Long categoryId, String categoryName, Long departmentId, String departmentName,
                                String title, String description, String attachmentUrl, Priority priority, Status status,
                                String resolutionRemarks, LocalDateTime resolvedAt, Boolean isEscalated,
                                LocalDateTime escalatedAt, LocalDateTime createdAt, LocalDateTime updatedAt, FeedbackDto feedback,
                                Long facultyId, String facultyName, String facultyCode, String facultyDesignation, String facultyEmail,
                                String subtype) {
        this(id, ticketNumber, studentId, studentName, studentEmail, categoryId, categoryName, departmentId, departmentName,
             title, description, attachmentUrl, priority, status, resolutionRemarks, resolvedAt, isEscalated, escalatedAt,
             createdAt, updatedAt, feedback, facultyId, facultyName, facultyCode, facultyDesignation, facultyEmail, subtype, 1, 0, null);
    }

    public ComplaintResponseDto(Long id, String ticketNumber, Long studentId, String studentName, String studentEmail,
                                Long categoryId, String categoryName, Long departmentId, String departmentName,
                                String title, String description, String attachmentUrl, Priority priority, Status status,
                                String resolutionRemarks, LocalDateTime resolvedAt, Boolean isEscalated,
                                LocalDateTime escalatedAt, LocalDateTime createdAt, LocalDateTime updatedAt, FeedbackDto feedback,
                                Long facultyId, String facultyName, String facultyCode, String facultyDesignation, String facultyEmail) {
        this(id, ticketNumber, studentId, studentName, studentEmail, categoryId, categoryName, departmentId, departmentName,
             title, description, attachmentUrl, priority, status, resolutionRemarks, resolvedAt, isEscalated, escalatedAt,
             createdAt, updatedAt, feedback, facultyId, facultyName, facultyCode, facultyDesignation, facultyEmail, null, 1, 0, null);
    }

    public ComplaintResponseDto(Long id, String ticketNumber, Long studentId, String studentName, String studentEmail,
                                Long categoryId, String categoryName, Long departmentId, String departmentName,
                                String title, String description, String attachmentUrl, Priority priority, Status status,
                                String resolutionRemarks, LocalDateTime resolvedAt, Boolean isEscalated,
                                LocalDateTime escalatedAt, LocalDateTime createdAt, LocalDateTime updatedAt, FeedbackDto feedback) {
        this(id, ticketNumber, studentId, studentName, studentEmail, categoryId, categoryName, departmentId, departmentName,
             title, description, attachmentUrl, priority, status, resolutionRemarks, resolvedAt, isEscalated, escalatedAt,
             createdAt, updatedAt, feedback, null, null, null, null, null, null, 1, 0, null);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTicketNumber() { return ticketNumber; }
    public void setTicketNumber(String ticketNumber) { this.ticketNumber = ticketNumber; }

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public String getStudentEmail() { return studentEmail; }
    public void setStudentEmail(String studentEmail) { this.studentEmail = studentEmail; }

    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }

    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }

    public Long getDepartmentId() { return departmentId; }
    public void setDepartmentId(Long departmentId) { this.departmentId = departmentId; }

    public String getDepartmentName() { return departmentName; }
    public void setDepartmentName(String departmentName) { this.departmentName = departmentName; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getAttachmentUrl() { return attachmentUrl; }
    public void setAttachmentUrl(String attachmentUrl) { this.attachmentUrl = attachmentUrl; }

    public Priority getPriority() { return priority; }
    public void setPriority(Priority priority) { this.priority = priority; }

    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    public String getResolutionRemarks() { return resolutionRemarks; }
    public void setResolutionRemarks(String resolutionRemarks) { this.resolutionRemarks = resolutionRemarks; }

    public LocalDateTime getResolvedAt() { return resolvedAt; }
    public void setResolvedAt(LocalDateTime resolvedAt) { this.resolvedAt = resolvedAt; }

    public Boolean getIsEscalated() { return isEscalated; }
    public void setIsEscalated(Boolean isEscalated) { this.isEscalated = isEscalated; }

    public LocalDateTime getEscalatedAt() { return escalatedAt; }
    public void setEscalatedAt(LocalDateTime escalatedAt) { this.escalatedAt = escalatedAt; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public FeedbackDto getFeedback() { return feedback; }
    public void setFeedback(FeedbackDto feedback) { this.feedback = feedback; }

    public Long getFacultyId() { return facultyId; }
    public void setFacultyId(Long facultyId) { this.facultyId = facultyId; }

    public String getFacultyName() { return facultyName; }
    public void setFacultyName(String facultyName) { this.facultyName = facultyName; }

    public String getFacultyCode() { return facultyCode; }
    public void setFacultyCode(String facultyCode) { this.facultyCode = facultyCode; }

    public String getFacultyDesignation() { return facultyDesignation; }
    public void setFacultyDesignation(String facultyDesignation) { this.facultyDesignation = facultyDesignation; }

    public String getFacultyEmail() { return facultyEmail; }
    public void setFacultyEmail(String facultyEmail) { this.facultyEmail = facultyEmail; }

    public String getSubtype() { return subtype; }
    public void setSubtype(String subtype) { this.subtype = subtype; }

    public Integer getCycleNumber() { return cycleNumber != null ? cycleNumber : 1; }
    public void setCycleNumber(Integer cycleNumber) { this.cycleNumber = cycleNumber != null ? cycleNumber : 1; }

    public Integer getReopenCount() { return reopenCount != null ? reopenCount : 0; }
    public void setReopenCount(Integer reopenCount) { this.reopenCount = reopenCount != null ? reopenCount : 0; }

    public String getReopenReason() { return reopenReason; }
    public void setReopenReason(String reopenReason) { this.reopenReason = reopenReason; }

    public static ComplaintResponseDtoBuilder builder() {
        return new ComplaintResponseDtoBuilder();
    }

    public static class ComplaintResponseDtoBuilder {
        private Long id;
        private String ticketNumber;
        private Long studentId;
        private String studentName;
        private String studentEmail;
        private Long categoryId;
        private String categoryName;
        private Long departmentId;
        private String departmentName;
        private String title;
        private String description;
        private String attachmentUrl;
        private Priority priority;
        private Status status;
        private String resolutionRemarks;
        private LocalDateTime resolvedAt;
        private Boolean isEscalated;
        private LocalDateTime escalatedAt;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
        private FeedbackDto feedback;
        private Long facultyId;
        private String facultyName;
        private String facultyCode;
        private String facultyDesignation;
        private String facultyEmail;
        private String subtype;
        private Integer cycleNumber = 1;
        private Integer reopenCount = 0;
        private String reopenReason;

        public ComplaintResponseDtoBuilder id(Long id) { this.id = id; return this; }
        public ComplaintResponseDtoBuilder ticketNumber(String ticketNumber) { this.ticketNumber = ticketNumber; return this; }
        public ComplaintResponseDtoBuilder studentId(Long studentId) { this.studentId = studentId; return this; }
        public ComplaintResponseDtoBuilder studentName(String studentName) { this.studentName = studentName; return this; }
        public ComplaintResponseDtoBuilder studentEmail(String studentEmail) { this.studentEmail = studentEmail; return this; }
        public ComplaintResponseDtoBuilder categoryId(Long categoryId) { this.categoryId = categoryId; return this; }
        public ComplaintResponseDtoBuilder categoryName(String categoryName) { this.categoryName = categoryName; return this; }
        public ComplaintResponseDtoBuilder departmentId(Long departmentId) { this.departmentId = departmentId; return this; }
        public ComplaintResponseDtoBuilder departmentName(String departmentName) { this.departmentName = departmentName; return this; }
        public ComplaintResponseDtoBuilder title(String title) { this.title = title; return this; }
        public ComplaintResponseDtoBuilder description(String description) { this.description = description; return this; }
        public ComplaintResponseDtoBuilder attachmentUrl(String attachmentUrl) { this.attachmentUrl = attachmentUrl; return this; }
        public ComplaintResponseDtoBuilder priority(Priority priority) { this.priority = priority; return this; }
        public ComplaintResponseDtoBuilder status(Status status) { this.status = status; return this; }
        public ComplaintResponseDtoBuilder resolutionRemarks(String resolutionRemarks) { this.resolutionRemarks = resolutionRemarks; return this; }
        public ComplaintResponseDtoBuilder resolvedAt(LocalDateTime resolvedAt) { this.resolvedAt = resolvedAt; return this; }
        public ComplaintResponseDtoBuilder isEscalated(Boolean isEscalated) { this.isEscalated = isEscalated; return this; }
        public ComplaintResponseDtoBuilder escalatedAt(LocalDateTime escalatedAt) { this.escalatedAt = escalatedAt; return this; }
        public ComplaintResponseDtoBuilder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }
        public ComplaintResponseDtoBuilder updatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; return this; }
        public ComplaintResponseDtoBuilder feedback(FeedbackDto feedback) { this.feedback = feedback; return this; }
        public ComplaintResponseDtoBuilder facultyId(Long facultyId) { this.facultyId = facultyId; return this; }
        public ComplaintResponseDtoBuilder facultyName(String facultyName) { this.facultyName = facultyName; return this; }
        public ComplaintResponseDtoBuilder facultyCode(String facultyCode) { this.facultyCode = facultyCode; return this; }
        public ComplaintResponseDtoBuilder facultyDesignation(String facultyDesignation) { this.facultyDesignation = facultyDesignation; return this; }
        public ComplaintResponseDtoBuilder facultyEmail(String facultyEmail) { this.facultyEmail = facultyEmail; return this; }
        public ComplaintResponseDtoBuilder subtype(String subtype) { this.subtype = subtype; return this; }
        public ComplaintResponseDtoBuilder cycleNumber(Integer cycleNumber) { this.cycleNumber = cycleNumber; return this; }
        public ComplaintResponseDtoBuilder reopenCount(Integer reopenCount) { this.reopenCount = reopenCount; return this; }
        public ComplaintResponseDtoBuilder reopenReason(String reopenReason) { this.reopenReason = reopenReason; return this; }

        public ComplaintResponseDto build() {
            return new ComplaintResponseDto(id, ticketNumber, studentId, studentName, studentEmail, categoryId, categoryName,
                    departmentId, departmentName, title, description, attachmentUrl, priority, status, resolutionRemarks,
                    resolvedAt, isEscalated, escalatedAt, createdAt, updatedAt, feedback,
                    facultyId, facultyName, facultyCode, facultyDesignation, facultyEmail, subtype,
                    cycleNumber, reopenCount, reopenReason);
        }
    }
}
