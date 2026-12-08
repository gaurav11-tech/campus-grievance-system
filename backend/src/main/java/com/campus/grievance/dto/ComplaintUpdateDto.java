package com.campus.grievance.dto;

import com.campus.grievance.entity.UpdateType;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ComplaintUpdateDto {
    private Long id;
    private Long complaintId;
    private Long userId;
    private String userName;
    private String userRole;
    private UpdateType updateType;
    private String message;
    private Boolean isInternal;
    private LocalDateTime createdAt;
    private List<UpdateAttachmentDto> attachments = new ArrayList<>();

    public ComplaintUpdateDto() {}

    public ComplaintUpdateDto(Long id, Long complaintId, Long userId, String userName, String userRole,
                              UpdateType updateType, String message, Boolean isInternal,
                              LocalDateTime createdAt, List<UpdateAttachmentDto> attachments) {
        this.id = id;
        this.complaintId = complaintId;
        this.userId = userId;
        this.userName = userName;
        this.userRole = userRole;
        this.updateType = updateType;
        this.message = message;
        this.isInternal = isInternal;
        this.createdAt = createdAt;
        if (attachments != null) {
            this.attachments = attachments;
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getComplaintId() { return complaintId; }
    public void setComplaintId(Long complaintId) { this.complaintId = complaintId; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }

    public String getUserRole() { return userRole; }
    public void setUserRole(String userRole) { this.userRole = userRole; }

    public UpdateType getUpdateType() { return updateType; }
    public void setUpdateType(UpdateType updateType) { this.updateType = updateType; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public Boolean getIsInternal() { return isInternal; }
    public void setIsInternal(Boolean isInternal) { this.isInternal = isInternal; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public List<UpdateAttachmentDto> getAttachments() { return attachments; }
    public void setAttachments(List<UpdateAttachmentDto> attachments) { this.attachments = attachments; }

    public static ComplaintUpdateDtoBuilder builder() {
        return new ComplaintUpdateDtoBuilder();
    }

    public static class ComplaintUpdateDtoBuilder {
        private Long id;
        private Long complaintId;
        private Long userId;
        private String userName;
        private String userRole;
        private UpdateType updateType;
        private String message;
        private Boolean isInternal;
        private LocalDateTime createdAt;
        private List<UpdateAttachmentDto> attachments = new ArrayList<>();

        public ComplaintUpdateDtoBuilder id(Long id) { this.id = id; return this; }
        public ComplaintUpdateDtoBuilder complaintId(Long complaintId) { this.complaintId = complaintId; return this; }
        public ComplaintUpdateDtoBuilder userId(Long userId) { this.userId = userId; return this; }
        public ComplaintUpdateDtoBuilder userName(String userName) { this.userName = userName; return this; }
        public ComplaintUpdateDtoBuilder userRole(String userRole) { this.userRole = userRole; return this; }
        public ComplaintUpdateDtoBuilder updateType(UpdateType updateType) { this.updateType = updateType; return this; }
        public ComplaintUpdateDtoBuilder message(String message) { this.message = message; return this; }
        public ComplaintUpdateDtoBuilder isInternal(Boolean isInternal) { this.isInternal = isInternal; return this; }
        public ComplaintUpdateDtoBuilder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }
        public ComplaintUpdateDtoBuilder attachments(List<UpdateAttachmentDto> attachments) { this.attachments = attachments; return this; }

        public ComplaintUpdateDto build() {
            return new ComplaintUpdateDto(id, complaintId, userId, userName, userRole, updateType, message, isInternal, createdAt, attachments);
        }
    }
}
