package com.campus.grievance.dto;

import jakarta.validation.constraints.NotBlank;

public class ReopenRequestDto {

    @NotBlank(message = "Reopen reason is mandatory")
    private String reason;

    public ReopenRequestDto() {}

    public ReopenRequestDto(String reason) {
        this.reason = reason;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
