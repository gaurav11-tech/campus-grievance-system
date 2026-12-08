package com.campus.grievance.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "status_history")
public class StatusHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "complaint_id", nullable = false)
    private Complaint complaint;

    @Enumerated(EnumType.STRING)
    @Column(name = "previous_status", length = 30)
    private Status previousStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "new_status", nullable = false, length = 30)
    private Status newStatus;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "changed_by_user_id", nullable = false)
    private User changedByUser;

    @Column(columnDefinition = "TEXT")
    private String remarks;

    @Column(name = "cycle_number")
    private Integer cycleNumber = 1;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    public StatusHistory() {}

    public StatusHistory(Long id, Complaint complaint, Status previousStatus, Status newStatus, User changedByUser, String remarks, Integer cycleNumber, LocalDateTime createdAt) {
        this.id = id;
        this.complaint = complaint;
        this.previousStatus = previousStatus;
        this.newStatus = newStatus;
        this.changedByUser = changedByUser;
        this.remarks = remarks;
        this.cycleNumber = cycleNumber != null ? cycleNumber : (complaint != null ? complaint.getCycleNumber() : 1);
        this.createdAt = createdAt;
    }

    public StatusHistory(Long id, Complaint complaint, Status previousStatus, Status newStatus, User changedByUser, String remarks, LocalDateTime createdAt) {
        this(id, complaint, previousStatus, newStatus, changedByUser, remarks, complaint != null ? complaint.getCycleNumber() : 1, createdAt);
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        if (this.cycleNumber == null && this.complaint != null) {
            this.cycleNumber = this.complaint.getCycleNumber();
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Complaint getComplaint() { return complaint; }
    public void setComplaint(Complaint complaint) { this.complaint = complaint; }

    public Status getPreviousStatus() { return previousStatus; }
    public void setPreviousStatus(Status previousStatus) { this.previousStatus = previousStatus; }

    public Status getNewStatus() { return newStatus; }
    public void setNewStatus(Status newStatus) { this.newStatus = newStatus; }

    public User getChangedByUser() { return changedByUser; }
    public void setChangedByUser(User changedByUser) { this.changedByUser = changedByUser; }

    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }

    public Integer getCycleNumber() { return cycleNumber; }
    public void setCycleNumber(Integer cycleNumber) { this.cycleNumber = cycleNumber; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public static StatusHistoryBuilder builder() {
        return new StatusHistoryBuilder();
    }

    public static class StatusHistoryBuilder {
        private Long id;
        private Complaint complaint;
        private Status previousStatus;
        private Status newStatus;
        private User changedByUser;
        private String remarks;
        private Integer cycleNumber;
        private LocalDateTime createdAt;

        public StatusHistoryBuilder id(Long id) { this.id = id; return this; }
        public StatusHistoryBuilder complaint(Complaint complaint) { this.complaint = complaint; return this; }
        public StatusHistoryBuilder previousStatus(Status previousStatus) { this.previousStatus = previousStatus; return this; }
        public StatusHistoryBuilder newStatus(Status newStatus) { this.newStatus = newStatus; return this; }
        public StatusHistoryBuilder changedByUser(User changedByUser) { this.changedByUser = changedByUser; return this; }
        public StatusHistoryBuilder remarks(String remarks) { this.remarks = remarks; return this; }
        public StatusHistoryBuilder cycleNumber(Integer cycleNumber) { this.cycleNumber = cycleNumber; return this; }
        public StatusHistoryBuilder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }

        public StatusHistory build() {
            Integer cycle = this.cycleNumber != null ? this.cycleNumber : (this.complaint != null ? this.complaint.getCycleNumber() : 1);
            return new StatusHistory(id, complaint, previousStatus, newStatus, changedByUser, remarks, cycle, createdAt);
        }
    }
}
