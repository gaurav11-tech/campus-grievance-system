package com.campus.grievance.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "update_attachments")
public class UpdateAttachment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "update_id", nullable = false)
    private ComplaintUpdate update;

    @Column(name = "file_url", nullable = false, length = 255)
    private String fileUrl;

    @Column(name = "file_name", nullable = false, length = 150)
    private String fileName;

    @Column(name = "file_size")
    private Long fileSize;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    public UpdateAttachment() {}

    public UpdateAttachment(Long id, ComplaintUpdate update, String fileUrl, String fileName, Long fileSize, LocalDateTime createdAt) {
        this.id = id;
        this.update = update;
        this.fileUrl = fileUrl;
        this.fileName = fileName;
        this.fileSize = fileSize;
        this.createdAt = createdAt;
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public ComplaintUpdate getUpdate() { return update; }
    public void setUpdate(ComplaintUpdate update) { this.update = update; }

    public String getFileUrl() { return fileUrl; }
    public void setFileUrl(String fileUrl) { this.fileUrl = fileUrl; }

    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }

    public Long getFileSize() { return fileSize; }
    public void setFileSize(Long fileSize) { this.fileSize = fileSize; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public static UpdateAttachmentBuilder builder() {
        return new UpdateAttachmentBuilder();
    }

    public static class UpdateAttachmentBuilder {
        private Long id;
        private ComplaintUpdate update;
        private String fileUrl;
        private String fileName;
        private Long fileSize;
        private LocalDateTime createdAt;

        public UpdateAttachmentBuilder id(Long id) { this.id = id; return this; }
        public UpdateAttachmentBuilder update(ComplaintUpdate update) { this.update = update; return this; }
        public UpdateAttachmentBuilder fileUrl(String fileUrl) { this.fileUrl = fileUrl; return this; }
        public UpdateAttachmentBuilder fileName(String fileName) { this.fileName = fileName; return this; }
        public UpdateAttachmentBuilder fileSize(Long fileSize) { this.fileSize = fileSize; return this; }
        public UpdateAttachmentBuilder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }

        public UpdateAttachment build() {
            return new UpdateAttachment(id, update, fileUrl, fileName, fileSize, createdAt);
        }
    }
}
