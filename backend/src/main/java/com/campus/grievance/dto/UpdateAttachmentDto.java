package com.campus.grievance.dto;

import java.time.LocalDateTime;

public class UpdateAttachmentDto {
    private Long id;
    private Long updateId;
    private String fileUrl;
    private String fileName;
    private Long fileSize;
    private LocalDateTime createdAt;

    public UpdateAttachmentDto() {}

    public UpdateAttachmentDto(Long id, Long updateId, String fileUrl, String fileName, Long fileSize, LocalDateTime createdAt) {
        this.id = id;
        this.updateId = updateId;
        this.fileUrl = fileUrl;
        this.fileName = fileName;
        this.fileSize = fileSize;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUpdateId() { return updateId; }
    public void setUpdateId(Long updateId) { this.updateId = updateId; }

    public String getFileUrl() { return fileUrl; }
    public void setFileUrl(String fileUrl) { this.fileUrl = fileUrl; }

    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }

    public Long getFileSize() { return fileSize; }
    public void setFileSize(Long fileSize) { this.fileSize = fileSize; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public static UpdateAttachmentDtoBuilder builder() {
        return new UpdateAttachmentDtoBuilder();
    }

    public static class UpdateAttachmentDtoBuilder {
        private Long id;
        private Long updateId;
        private String fileUrl;
        private String fileName;
        private Long fileSize;
        private LocalDateTime createdAt;

        public UpdateAttachmentDtoBuilder id(Long id) { this.id = id; return this; }
        public UpdateAttachmentDtoBuilder updateId(Long updateId) { this.updateId = updateId; return this; }
        public UpdateAttachmentDtoBuilder fileUrl(String fileUrl) { this.fileUrl = fileUrl; return this; }
        public UpdateAttachmentDtoBuilder fileName(String fileName) { this.fileName = fileName; return this; }
        public UpdateAttachmentDtoBuilder fileSize(Long fileSize) { this.fileSize = fileSize; return this; }
        public UpdateAttachmentDtoBuilder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }

        public UpdateAttachmentDto build() {
            return new UpdateAttachmentDto(id, updateId, fileUrl, fileName, fileSize, createdAt);
        }
    }
}
