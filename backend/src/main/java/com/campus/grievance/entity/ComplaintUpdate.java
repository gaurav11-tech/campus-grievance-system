package com.campus.grievance.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "complaint_updates")
public class ComplaintUpdate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "complaint_id", nullable = false)
    private Complaint complaint;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(name = "update_type", nullable = false, length = 30)
    private UpdateType updateType = UpdateType.PUBLIC_UPDATE;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String message;

    @Column(name = "is_internal", nullable = false)
    private Boolean isInternal = false;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "update", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<UpdateAttachment> attachments = new ArrayList<>();

    public ComplaintUpdate() {}

    public ComplaintUpdate(Long id, Complaint complaint, User user, UpdateType updateType, String message, Boolean isInternal, LocalDateTime createdAt, List<UpdateAttachment> attachments) {
        this.id = id;
        this.complaint = complaint;
        this.user = user;
        this.updateType = updateType != null ? updateType : UpdateType.PUBLIC_UPDATE;
        this.message = message;
        this.isInternal = isInternal != null ? isInternal : false;
        this.createdAt = createdAt;
        if (attachments != null) {
            this.attachments = attachments;
        }
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        if (this.isInternal == null) {
            this.isInternal = false;
        }
        if (this.updateType == null) {
            this.updateType = UpdateType.PUBLIC_UPDATE;
        }
    }

    public void addAttachment(UpdateAttachment attachment) {
        attachments.add(attachment);
        attachment.setUpdate(this);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Complaint getComplaint() { return complaint; }
    public void setComplaint(Complaint complaint) { this.complaint = complaint; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public UpdateType getUpdateType() { return updateType; }
    public void setUpdateType(UpdateType updateType) { this.updateType = updateType; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public Boolean getIsInternal() { return isInternal; }
    public void setIsInternal(Boolean isInternal) { this.isInternal = isInternal; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public List<UpdateAttachment> getAttachments() { return attachments; }
    public void setAttachments(List<UpdateAttachment> attachments) { this.attachments = attachments; }

    public static ComplaintUpdateBuilder builder() {
        return new ComplaintUpdateBuilder();
    }

    public static class ComplaintUpdateBuilder {
        private Long id;
        private Complaint complaint;
        private User user;
        private UpdateType updateType = UpdateType.PUBLIC_UPDATE;
        private String message;
        private Boolean isInternal = false;
        private LocalDateTime createdAt;
        private List<UpdateAttachment> attachments = new ArrayList<>();

        public ComplaintUpdateBuilder id(Long id) { this.id = id; return this; }
        public ComplaintUpdateBuilder complaint(Complaint complaint) { this.complaint = complaint; return this; }
        public ComplaintUpdateBuilder user(User user) { this.user = user; return this; }
        public ComplaintUpdateBuilder updateType(UpdateType updateType) { this.updateType = updateType; return this; }
        public ComplaintUpdateBuilder message(String message) { this.message = message; return this; }
        public ComplaintUpdateBuilder isInternal(Boolean isInternal) { this.isInternal = isInternal; return this; }
        public ComplaintUpdateBuilder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }
        public ComplaintUpdateBuilder attachments(List<UpdateAttachment> attachments) { this.attachments = attachments; return this; }

        public ComplaintUpdate build() {
            return new ComplaintUpdate(id, complaint, user, updateType, message, isInternal, createdAt, attachments);
        }
    }
}
