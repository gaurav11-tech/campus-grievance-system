package com.campus.grievance.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "complaints")
public class Complaint {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "ticket_number", nullable = false, unique = true, length = 30)
    private String ticketNumber;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "student_id", nullable = false)
    private User student;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "category_id", nullable = false)
    private ComplaintCategory category;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "department_id", nullable = false)
    private Department department;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "faculty_id")
    private Faculty faculty;

    @Column(name = "subtype", length = 100)
    private String subtype;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String description;

    @Column(name = "attachment_url", length = 255)
    private String attachmentUrl;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Priority priority = Priority.MEDIUM;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Status status = Status.RAISED;

    @Column(name = "resolution_remarks", columnDefinition = "TEXT")
    private String resolutionRemarks;

    @Column(name = "resolved_at")
    private LocalDateTime resolvedAt;

    @Column(name = "is_escalated", nullable = false)
    private Boolean isEscalated = false;

    @Column(name = "escalated_at")
    private LocalDateTime escalatedAt;

    @Column(name = "cycle_number", nullable = false)
    private Integer cycleNumber = 1;

    @Column(name = "reopen_count", nullable = false)
    private Integer reopenCount = 0;

    @Column(name = "reopen_reason", columnDefinition = "TEXT")
    private String reopenReason;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public Complaint() {}

    public Complaint(Long id, String ticketNumber, User student, ComplaintCategory category, Department department, Faculty faculty,
                     String subtype, String title, String description, String attachmentUrl, Priority priority, Status status,
                     String resolutionRemarks, LocalDateTime resolvedAt, Boolean isEscalated, LocalDateTime escalatedAt,
                     LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.ticketNumber = ticketNumber;
        this.student = student;
        this.category = category;
        this.department = department;
        this.faculty = faculty;
        this.subtype = subtype;
        this.title = title;
        this.description = description;
        this.attachmentUrl = attachmentUrl;
        this.priority = priority != null ? priority : Priority.MEDIUM;
        this.status = status != null ? status : Status.RAISED;
        this.resolutionRemarks = resolutionRemarks;
        this.resolvedAt = resolvedAt;
        this.isEscalated = isEscalated != null ? isEscalated : false;
        this.escalatedAt = escalatedAt;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Complaint(Long id, String ticketNumber, User student, ComplaintCategory category, Department department, Faculty faculty,
                     String title, String description, String attachmentUrl, Priority priority, Status status,
                     String resolutionRemarks, LocalDateTime resolvedAt, Boolean isEscalated, LocalDateTime escalatedAt,
                     LocalDateTime createdAt, LocalDateTime updatedAt) {
        this(id, ticketNumber, student, category, department, faculty, null, title, description, attachmentUrl, priority, status,
             resolutionRemarks, resolvedAt, isEscalated, escalatedAt, createdAt, updatedAt);
    }

    public Complaint(Long id, String ticketNumber, User student, ComplaintCategory category, Department department,
                     String title, String description, String attachmentUrl, Priority priority, Status status,
                     String resolutionRemarks, LocalDateTime resolvedAt, Boolean isEscalated, LocalDateTime escalatedAt,
                     LocalDateTime createdAt, LocalDateTime updatedAt) {
        this(id, ticketNumber, student, category, department, null, null, title, description, attachmentUrl, priority, status,
             resolutionRemarks, resolvedAt, isEscalated, escalatedAt, createdAt, updatedAt);
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTicketNumber() { return ticketNumber; }
    public void setTicketNumber(String ticketNumber) { this.ticketNumber = ticketNumber; }

    public User getStudent() { return student; }
    public void setStudent(User student) { this.student = student; }

    public ComplaintCategory getCategory() { return category; }
    public void setCategory(ComplaintCategory category) { this.category = category; }

    public Department getDepartment() { return department; }
    public void setDepartment(Department department) { this.department = department; }

    public Faculty getFaculty() { return faculty; }
    public void setFaculty(Faculty faculty) { this.faculty = faculty; }

    public String getSubtype() { return subtype; }
    public void setSubtype(String subtype) { this.subtype = subtype; }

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

    public Integer getCycleNumber() { return cycleNumber != null ? cycleNumber : 1; }
    public void setCycleNumber(Integer cycleNumber) { this.cycleNumber = cycleNumber != null ? cycleNumber : 1; }

    public Integer getReopenCount() { return reopenCount != null ? reopenCount : 0; }
    public void setReopenCount(Integer reopenCount) { this.reopenCount = reopenCount != null ? reopenCount : 0; }

    public String getReopenReason() { return reopenReason; }
    public void setReopenReason(String reopenReason) { this.reopenReason = reopenReason; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public static ComplaintBuilder builder() {
        return new ComplaintBuilder();
    }

    public static class ComplaintBuilder {
        private Long id;
        private String ticketNumber;
        private User student;
        private ComplaintCategory category;
        private Department department;
        private Faculty faculty;
        private String subtype;
        private String title;
        private String description;
        private String attachmentUrl;
        private Priority priority = Priority.MEDIUM;
        private Status status = Status.RAISED;
        private String resolutionRemarks;
        private LocalDateTime resolvedAt;
        private Boolean isEscalated = false;
        private LocalDateTime escalatedAt;
        private Integer cycleNumber = 1;
        private Integer reopenCount = 0;
        private String reopenReason;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        public ComplaintBuilder id(Long id) { this.id = id; return this; }
        public ComplaintBuilder ticketNumber(String ticketNumber) { this.ticketNumber = ticketNumber; return this; }
        public ComplaintBuilder student(User student) { this.student = student; return this; }
        public ComplaintBuilder category(ComplaintCategory category) { this.category = category; return this; }
        public ComplaintBuilder department(Department department) { this.department = department; return this; }
        public ComplaintBuilder faculty(Faculty faculty) { this.faculty = faculty; return this; }
        public ComplaintBuilder subtype(String subtype) { this.subtype = subtype; return this; }
        public ComplaintBuilder title(String title) { this.title = title; return this; }
        public ComplaintBuilder description(String description) { this.description = description; return this; }
        public ComplaintBuilder attachmentUrl(String attachmentUrl) { this.attachmentUrl = attachmentUrl; return this; }
        public ComplaintBuilder priority(Priority priority) { this.priority = priority; return this; }
        public ComplaintBuilder status(Status status) { this.status = status; return this; }
        public ComplaintBuilder resolutionRemarks(String resolutionRemarks) { this.resolutionRemarks = resolutionRemarks; return this; }
        public ComplaintBuilder resolvedAt(LocalDateTime resolvedAt) { this.resolvedAt = resolvedAt; return this; }
        public ComplaintBuilder isEscalated(Boolean isEscalated) { this.isEscalated = isEscalated; return this; }
        public ComplaintBuilder escalatedAt(LocalDateTime escalatedAt) { this.escalatedAt = escalatedAt; return this; }
        public ComplaintBuilder cycleNumber(Integer cycleNumber) { this.cycleNumber = cycleNumber; return this; }
        public ComplaintBuilder reopenCount(Integer reopenCount) { this.reopenCount = reopenCount; return this; }
        public ComplaintBuilder reopenReason(String reopenReason) { this.reopenReason = reopenReason; return this; }
        public ComplaintBuilder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }
        public ComplaintBuilder updatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; return this; }

        public Complaint build() {
            Complaint c = new Complaint(id, ticketNumber, student, category, department, faculty, subtype, title, description,
                    attachmentUrl, priority, status, resolutionRemarks, resolvedAt, isEscalated, escalatedAt, createdAt, updatedAt);
            if (this.cycleNumber != null) c.setCycleNumber(this.cycleNumber);
            if (this.reopenCount != null) c.setReopenCount(this.reopenCount);
            if (this.reopenReason != null) c.setReopenReason(this.reopenReason);
            return c;
        }
    }
}
