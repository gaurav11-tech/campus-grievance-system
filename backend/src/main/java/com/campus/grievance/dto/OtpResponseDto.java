package com.campus.grievance.dto;

public class OtpResponseDto {

    private String email;
    private Boolean emailVerified;
    private int cooldownSeconds;
    private String message;

    public OtpResponseDto() {}

    public OtpResponseDto(String email, Boolean emailVerified, int cooldownSeconds, String message) {
        this.email = email;
        this.emailVerified = emailVerified;
        this.cooldownSeconds = cooldownSeconds;
        this.message = message;
    }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public Boolean getEmailVerified() { return emailVerified; }
    public void setEmailVerified(Boolean emailVerified) { this.emailVerified = emailVerified; }

    public int getCooldownSeconds() { return cooldownSeconds; }
    public void setCooldownSeconds(int cooldownSeconds) { this.cooldownSeconds = cooldownSeconds; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public static OtpResponseDtoBuilder builder() {
        return new OtpResponseDtoBuilder();
    }

    public static class OtpResponseDtoBuilder {
        private String email;
        private Boolean emailVerified;
        private int cooldownSeconds;
        private String message;

        public OtpResponseDtoBuilder email(String email) { this.email = email; return this; }
        public OtpResponseDtoBuilder emailVerified(Boolean emailVerified) { this.emailVerified = emailVerified; return this; }
        public OtpResponseDtoBuilder cooldownSeconds(int cooldownSeconds) { this.cooldownSeconds = cooldownSeconds; return this; }
        public OtpResponseDtoBuilder message(String message) { this.message = message; return this; }

        public OtpResponseDto build() {
            return new OtpResponseDto(email, emailVerified, cooldownSeconds, message);
        }
    }
}
