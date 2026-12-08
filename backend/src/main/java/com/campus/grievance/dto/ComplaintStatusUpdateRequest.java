package com.campus.grievance.dto;

import com.campus.grievance.entity.Status;
import jakarta.validation.constraints.NotNull;

public class ComplaintStatusUpdateRequest {

    @NotNull(message = "New status is required")
    private Status status;

    private String resolutionRemarks;

    public ComplaintStatusUpdateRequest() {}

    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    public String getResolutionRemarks() { return resolutionRemarks; }
    public void setResolutionRemarks(String resolutionRemarks) { this.resolutionRemarks = resolutionRemarks; }
}
