package com.campus.grievance.dto;

import jakarta.validation.constraints.NotNull;

public class ReopenReviewRequestDto {

    @NotNull(message = "Review action (APPROVE or REJECT) is required")
    private ReopenReviewAction action;

    private String remarks;

    public ReopenReviewRequestDto() {}

    public ReopenReviewRequestDto(ReopenReviewAction action, String remarks) {
        this.action = action;
        this.remarks = remarks;
    }

    public ReopenReviewAction getAction() {
        return action;
    }

    public void setAction(ReopenReviewAction action) {
        this.action = action;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
}
