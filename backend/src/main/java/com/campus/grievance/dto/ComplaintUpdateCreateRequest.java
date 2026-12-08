package com.campus.grievance.dto;

import com.campus.grievance.entity.UpdateType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class ComplaintUpdateCreateRequest {

    @NotNull(message = "Update type is required")
    private UpdateType updateType = UpdateType.PUBLIC_UPDATE;

    @NotBlank(message = "Update message is required")
    @Size(min = 3, message = "Message must be at least 3 characters long")
    private String message;

    private Boolean isInternal = false;

    public ComplaintUpdateCreateRequest() {}

    public ComplaintUpdateCreateRequest(UpdateType updateType, String message, Boolean isInternal) {
        this.updateType = updateType;
        this.message = message;
        this.isInternal = isInternal != null ? isInternal : false;
    }

    public UpdateType getUpdateType() { return updateType; }
    public void setUpdateType(UpdateType updateType) { this.updateType = updateType; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public Boolean getIsInternal() { return isInternal; }
    public void setIsInternal(Boolean isInternal) { this.isInternal = isInternal; }
}
