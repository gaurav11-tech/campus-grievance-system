package com.campus.grievance.service;

import com.campus.grievance.entity.OtpChallenge;
import com.campus.grievance.entity.OtpPurpose;
import com.campus.grievance.exception.BusinessRuleViolationException;
import com.campus.grievance.repository.OtpChallengeRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.HexFormat;
import java.util.List;

@Service
public class OtpService {

    private final OtpChallengeRepository otpChallengeRepository;
    private final SecureRandom secureRandom = new SecureRandom();

    @Value("${app.otp.secret:404E635266556A586E3272357538782F413F4428472B4B6250655368566D5970}")
    private String otpSecret;

    @Value("${app.otp.expiration-minutes:5}")
    private int expirationMinutes;

    @Value("${app.otp.cooldown-seconds:60}")
    private int cooldownSeconds;

    @Value("${app.otp.max-attempts:5}")
    private int maxAttempts;

    public OtpService(OtpChallengeRepository otpChallengeRepository) {
        this.otpChallengeRepository = otpChallengeRepository;
    }

    public String generateOtpCode() {
        int code = secureRandom.nextInt(1_000_000);
        return String.format("%06d", code);
    }

    public String computeHmac(String otp, String email, OtpPurpose purpose) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec keySpec = new SecretKeySpec(otpSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
            mac.init(keySpec);
            String payload = email.toLowerCase().trim() + ":" + purpose.name() + ":" + otp.trim();
            byte[] rawHash = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(rawHash);
        } catch (Exception e) {
            throw new RuntimeException("Failed to compute OTP verifier", e);
        }
    }

    public boolean verifyOtpHash(String inputOtp, String email, OtpPurpose purpose, String storedVerifier) {
        if (inputOtp == null || storedVerifier == null) return false;
        String computed = computeHmac(inputOtp, email, purpose);
        return MessageDigest.isEqual(
                computed.getBytes(StandardCharsets.UTF_8),
                storedVerifier.getBytes(StandardCharsets.UTF_8)
        );
    }

    @Transactional
    public String createOtpChallenge(String email, OtpPurpose purpose, String ipAddress) {
        String normalizedEmail = email.toLowerCase().trim();
        LocalDateTime now = LocalDateTime.now();

        // 1. Check existing unconsumed challenge for cooldown
        List<OtpChallenge> existingActive = otpChallengeRepository.findActiveChallengesForUpdate(normalizedEmail, purpose);
        if (!existingActive.isEmpty()) {
            OtpChallenge latest = existingActive.get(0);
            if (now.isBefore(latest.getResendAvailableAt())) {
                long remainingSeconds = Duration.between(now, latest.getResendAvailableAt()).getSeconds() + 1;
                throw new BusinessRuleViolationException("Please wait " + remainingSeconds + " seconds before requesting a new code.");
            }
        }

        // 2. Check rate limits (e.g. max 10 requests per hour per email)
        long recentCount = otpChallengeRepository.countByEmailAndCreatedAtAfter(normalizedEmail, now.minusHours(1));
        if (recentCount >= 10) {
            throw new BusinessRuleViolationException("Too many OTP requests for this email. Please try again after an hour.");
        }

        // 3. Invalidate previous active challenges for this email and purpose
        otpChallengeRepository.invalidateActiveChallenges(normalizedEmail, purpose);

        // 4. Generate 6-digit OTP
        String otpCode = generateOtpCode();
        String verifier = computeHmac(otpCode, normalizedEmail, purpose);

        // 5. Persist challenge
        OtpChallenge challenge = OtpChallenge.builder()
                .email(normalizedEmail)
                .purpose(purpose)
                .otpVerifier(verifier)
                .expiresAt(now.plusMinutes(expirationMinutes))
                .resendAvailableAt(now.plusSeconds(cooldownSeconds))
                .attemptCount(0)
                .maxAttempts(maxAttempts)
                .consumed(false)
                .ipAddress(ipAddress)
                .build();

        otpChallengeRepository.save(challenge);

        return otpCode;
    }

    @Transactional
    public void verifyOtpChallenge(String email, OtpPurpose purpose, String inputOtp) {
        if (inputOtp == null || inputOtp.trim().isEmpty()) {
            throw new BusinessRuleViolationException("Verification code is required");
        }

        String normalizedEmail = email.toLowerCase().trim();
        LocalDateTime now = LocalDateTime.now();

        List<OtpChallenge> activeChallenges = otpChallengeRepository.findActiveChallengesForUpdate(normalizedEmail, purpose);
        if (activeChallenges.isEmpty()) {
            throw new BusinessRuleViolationException("No active verification code found. Please request a new code.");
        }

        OtpChallenge challenge = activeChallenges.get(0);

        if (Boolean.TRUE.equals(challenge.getConsumed())) {
            throw new BusinessRuleViolationException("Verification code has already been used. Please request a new code.");
        }

        if (now.isAfter(challenge.getExpiresAt())) {
            challenge.setConsumed(true);
            otpChallengeRepository.save(challenge);
            throw new BusinessRuleViolationException("Verification code has expired. Please request a new code.");
        }

        if (challenge.getAttemptCount() >= challenge.getMaxAttempts()) {
            challenge.setConsumed(true);
            otpChallengeRepository.save(challenge);
            throw new BusinessRuleViolationException("Maximum attempts reached. Please request a new verification code.");
        }

        boolean isValid = verifyOtpHash(inputOtp.trim(), normalizedEmail, purpose, challenge.getOtpVerifier());
        if (!isValid) {
            int newAttemptCount = challenge.getAttemptCount() + 1;
            challenge.setAttemptCount(newAttemptCount);
            if (newAttemptCount >= challenge.getMaxAttempts()) {
                challenge.setConsumed(true);
            }
            otpChallengeRepository.save(challenge);

            int remaining = challenge.getMaxAttempts() - newAttemptCount;
            if (remaining > 0) {
                throw new BusinessRuleViolationException("Invalid verification code. " + remaining + " attempts remaining.");
            } else {
                throw new BusinessRuleViolationException("Maximum attempts reached. Please request a new verification code.");
            }
        }

        // Successfully verified: consume challenge
        challenge.setConsumed(true);
        otpChallengeRepository.save(challenge);
    }
}
