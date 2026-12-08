package com.campus.grievance.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "otp_challenges", indexes = {
    @Index(name = "idx_otp_challenges_email_purpose", columnList = "email, purpose"),
    @Index(name = "idx_otp_challenges_consumed", columnList = "consumed"),
    @Index(name = "idx_otp_challenges_expires", columnList = "expires_at")
})
public class OtpChallenge {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String email;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private OtpPurpose purpose;

    @Column(name = "otp_verifier", nullable = false)
    private String otpVerifier;

    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expiresAt;

    @Column(name = "resend_available_at", nullable = false)
    private LocalDateTime resendAvailableAt;

    @Column(name = "attempt_count", nullable = false)
    private Integer attemptCount = 0;

    @Column(name = "max_attempts", nullable = false)
    private Integer maxAttempts = 5;

    @Column(nullable = false)
    private Boolean consumed = false;

    @Column(name = "ip_address", length = 50)
    private String ipAddress;

    @Version
    @Column(nullable = false)
    private Long version = 0L;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    public OtpChallenge() {}

    public OtpChallenge(Long id, String email, OtpPurpose purpose, String otpVerifier,
                        LocalDateTime expiresAt, LocalDateTime resendAvailableAt,
                        Integer attemptCount, Integer maxAttempts, Boolean consumed,
                        String ipAddress, Long version, LocalDateTime createdAt) {
        this.id = id;
        this.email = email;
        this.purpose = purpose;
        this.otpVerifier = otpVerifier;
        this.expiresAt = expiresAt;
        this.resendAvailableAt = resendAvailableAt;
        this.attemptCount = attemptCount != null ? attemptCount : 0;
        this.maxAttempts = maxAttempts != null ? maxAttempts : 5;
        this.consumed = consumed != null ? consumed : false;
        this.ipAddress = ipAddress;
        this.version = version != null ? version : 0L;
        this.createdAt = createdAt;
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        if (this.attemptCount == null) this.attemptCount = 0;
        if (this.maxAttempts == null) this.maxAttempts = 5;
        if (this.consumed == null) this.consumed = false;
        if (this.version == null) this.version = 0L;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public OtpPurpose getPurpose() { return purpose; }
    public void setPurpose(OtpPurpose purpose) { this.purpose = purpose; }

    public String getOtpVerifier() { return otpVerifier; }
    public void setOtpVerifier(String otpVerifier) { this.otpVerifier = otpVerifier; }

    public LocalDateTime getExpiresAt() { return expiresAt; }
    public void setExpiresAt(LocalDateTime expiresAt) { this.expiresAt = expiresAt; }

    public LocalDateTime getResendAvailableAt() { return resendAvailableAt; }
    public void setResendAvailableAt(LocalDateTime resendAvailableAt) { this.resendAvailableAt = resendAvailableAt; }

    public Integer getAttemptCount() { return attemptCount; }
    public void setAttemptCount(Integer attemptCount) { this.attemptCount = attemptCount; }

    public Integer getMaxAttempts() { return maxAttempts; }
    public void setMaxAttempts(Integer maxAttempts) { this.maxAttempts = maxAttempts; }

    public Boolean getConsumed() { return consumed; }
    public void setConsumed(Boolean consumed) { this.consumed = consumed; }

    public String getIpAddress() { return ipAddress; }
    public void setIpAddress(String ipAddress) { this.ipAddress = ipAddress; }

    public Long getVersion() { return version; }
    public void setVersion(Long version) { this.version = version; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public static OtpChallengeBuilder builder() {
        return new OtpChallengeBuilder();
    }

    public static class OtpChallengeBuilder {
        private Long id;
        private String email;
        private OtpPurpose purpose;
        private String otpVerifier;
        private LocalDateTime expiresAt;
        private LocalDateTime resendAvailableAt;
        private Integer attemptCount = 0;
        private Integer maxAttempts = 5;
        private Boolean consumed = false;
        private String ipAddress;
        private Long version = 0L;
        private LocalDateTime createdAt;

        public OtpChallengeBuilder id(Long id) { this.id = id; return this; }
        public OtpChallengeBuilder email(String email) { this.email = email; return this; }
        public OtpChallengeBuilder purpose(OtpPurpose purpose) { this.purpose = purpose; return this; }
        public OtpChallengeBuilder otpVerifier(String otpVerifier) { this.otpVerifier = otpVerifier; return this; }
        public OtpChallengeBuilder expiresAt(LocalDateTime expiresAt) { this.expiresAt = expiresAt; return this; }
        public OtpChallengeBuilder resendAvailableAt(LocalDateTime resendAvailableAt) { this.resendAvailableAt = resendAvailableAt; return this; }
        public OtpChallengeBuilder attemptCount(Integer attemptCount) { this.attemptCount = attemptCount; return this; }
        public OtpChallengeBuilder maxAttempts(Integer maxAttempts) { this.maxAttempts = maxAttempts; return this; }
        public OtpChallengeBuilder consumed(Boolean consumed) { this.consumed = consumed; return this; }
        public OtpChallengeBuilder ipAddress(String ipAddress) { this.ipAddress = ipAddress; return this; }
        public OtpChallengeBuilder version(Long version) { this.version = version; return this; }
        public OtpChallengeBuilder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }

        public OtpChallenge build() {
            return new OtpChallenge(id, email, purpose, otpVerifier, expiresAt, resendAvailableAt,
                    attemptCount, maxAttempts, consumed, ipAddress, version, createdAt);
        }
    }
}
