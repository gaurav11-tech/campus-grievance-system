package com.campus.grievance.dto;

import com.campus.grievance.entity.Status;
import java.time.LocalDateTime;

public class StatusHistoryDto {
    private Long id;
    private Long complaintId;
    private Status previousStatus;
    private Status newStatus;
    private Long changedByUserId;
    private String changedByUserName;
    private String remarks;
    private Integer cycleNumber = 1;
    private LocalDateTime createdAt;

    public StatusHistoryDto() {}

    public StatusHistoryDto(Long id, Long complaintId, Status previousStatus, Status newStatus, Long changedByUserId, String changedByUserName, String remarks, Integer cycleNumber, LocalDateTime createdAt) {
        this.id = id;
        this.complaintId = complaintId;
        this.previousStatus = previousStatus;
        this.newStatus = newStatus;
        this.changedByUserId = changedByUserId;
        this.changedByUserName = changedByUserName;
        this.remarks = remarks;
        this.cycleNumber = cycleNumber != null ? cycleNumber : 1;
        this.createdAt = createdAt;
    }

    public StatusHistoryDto(Long id, Long complaintId, Status previousStatus, Status newStatus, Long changedByUserId, String changedByUserName, String remarks, LocalDateTime createdAt) {
        this(id, complaintId, previousStatus, newStatus, changedByUserId, changedByUserName, remarks, 1, createdAt);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getComplaintId() { return complaintId; }
    public void setComplaintId(Long complaintId) { this.complaintId = complaintId; }

    public Status getPreviousStatus() { return previousStatus; }
    public void setPreviousStatus(Status previousStatus) { this.previousStatus = previousStatus; }

    public Status getNewStatus() { return newStatus; }
    public void setNewStatus(Status newStatus) { this.newStatus = newStatus; }

    public Long getChangedByUserId() { return changedByUserId; }
    public void setChangedByUserId(Long changedByUserId) { this.changedByUserId = changedByUserId; }

    public String getChangedByUserName() { return changedByUserName; }
    public void setChangedByUserName(String changedByUserName) { this.changedByUserName = changedByUserName; }

    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }

    public Integer getCycleNumber() { return cycleNumber != null ? cycleNumber : 1; }
    public void setCycleNumber(Integer cycleNumber) { this.cycleNumber = cycleNumber != null ? cycleNumber : 1; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public static StatusHistoryDtoBuilder builder() {
        return new StatusHistoryDtoBuilder();
    }

    public static class StatusHistoryDtoBuilder {
        private Long id;
        private Long complaintId;
        private Status previousStatus;
        private Status newStatus;
        private Long changedByUserId;
        private String changedByUserName;
        private String remarks;
        private Integer cycleNumber = 1;
        private LocalDateTime createdAt;

        public StatusHistoryDtoBuilder id(Long id) { this.id = id; return this; }
        public StatusHistoryDtoBuilder complaintId(Long complaintId) { this.complaintId = complaintId; return this; }
        public StatusHistoryDtoBuilder previousStatus(Status previousStatus) { this.previousStatus = previousStatus; return this; }
        public StatusHistoryDtoBuilder newStatus(Status newStatus) { this.newStatus = newStatus; return this; }
        public StatusHistoryDtoBuilder changedByUserId(Long changedByUserId) { this.changedByUserId = changedByUserId; return this; }
        public StatusHistoryDtoBuilder changedByUserName(String changedByUserName) { this.changedByUserName = changedByUserName; return this; }
        public StatusHistoryDtoBuilder remarks(String remarks) { this.remarks = remarks; return this; }
        public StatusHistoryDtoBuilder cycleNumber(Integer cycleNumber) { this.cycleNumber = cycleNumber; return this; }
        public StatusHistoryDtoBuilder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }

        public StatusHistoryDto build() {
            return new StatusHistoryDto(id, complaintId, previousStatus, newStatus, changedByUserId, changedByUserName, remarks, cycleNumber, createdAt);
        }
    }
}
