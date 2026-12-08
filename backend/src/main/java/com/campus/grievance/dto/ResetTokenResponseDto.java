package com.campus.grievance.dto;

public class ResetTokenResponseDto {

    private String resetToken;
    private String email;

    public ResetTokenResponseDto() {}

    public ResetTokenResponseDto(String resetToken, String email) {
        this.resetToken = resetToken;
        this.email = email;
    }

    public String getResetToken() { return resetToken; }
    public void setResetToken(String resetToken) { this.resetToken = resetToken; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}
