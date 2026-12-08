package com.campus.grievance.service;

import com.campus.grievance.dto.*;
import com.campus.grievance.entity.Department;
import com.campus.grievance.entity.OtpPurpose;
import com.campus.grievance.entity.PasswordResetToken;
import com.campus.grievance.entity.Role;
import com.campus.grievance.entity.User;
import com.campus.grievance.exception.BusinessRuleViolationException;
import com.campus.grievance.exception.ResourceNotFoundException;
import com.campus.grievance.repository.DepartmentRepository;
import com.campus.grievance.repository.OtpChallengeRepository;
import com.campus.grievance.repository.PasswordResetTokenRepository;
import com.campus.grievance.repository.UserRepository;
import com.campus.grievance.security.JwtTokenProvider;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.HexFormat;
import java.util.Optional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider tokenProvider;
    private final OtpService otpService;
    private final EmailService emailService;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final OtpChallengeRepository otpChallengeRepository;

    public AuthService(UserRepository userRepository,
                       DepartmentRepository departmentRepository,
                       PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager,
                       JwtTokenProvider tokenProvider,
                       OtpService otpService,
                       EmailService emailService,
                       PasswordResetTokenRepository passwordResetTokenRepository,
                       OtpChallengeRepository otpChallengeRepository) {
        this.userRepository = userRepository;
        this.departmentRepository = departmentRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.tokenProvider = tokenProvider;
        this.otpService = otpService;
        this.emailService = emailService;
        this.passwordResetTokenRepository = passwordResetTokenRepository;
        this.otpChallengeRepository = otpChallengeRepository;
    }

    @Transactional
    public OtpResponseDto register(RegisterRequest request, String ipAddress) {
        String normalizedEmail = request.getEmail().toLowerCase().trim();

        Optional<User> existingUserOpt = userRepository.findByEmail(normalizedEmail);
        User user;

        if (existingUserOpt.isPresent()) {
            User existing = existingUserOpt.get();
            if (Boolean.TRUE.equals(existing.getEmailVerified())) {
                throw new BusinessRuleViolationException("Email address is already registered");
            }
            Department department = null;
            if (request.getDepartmentId() != null) {
                department = departmentRepository.findById(request.getDepartmentId())
                        .orElseThrow(() -> new ResourceNotFoundException("Department", "id", request.getDepartmentId()));
            }
            existing.setFullName(request.getFullName().trim());
            existing.setPassword(passwordEncoder.encode(request.getPassword()));
            existing.setStudentId(request.getStudentId());
            existing.setDepartment(department);
            existing.setIsActive(Boolean.TRUE);
            existing.setEmailVerified(Boolean.FALSE);
            user = userRepository.save(existing);
        } else {
            Department department = null;
            if (request.getDepartmentId() != null) {
                department = departmentRepository.findById(request.getDepartmentId())
                        .orElseThrow(() -> new ResourceNotFoundException("Department", "id", request.getDepartmentId()));
            }

            user = User.builder()
                    .fullName(request.getFullName().trim())
                    .email(normalizedEmail)
                    .password(passwordEncoder.encode(request.getPassword()))
                    .role(Role.STUDENT) // Force STUDENT role to prevent privilege escalation via public API
                    .studentId(request.getStudentId())
                    .department(department)
                    .isActive(Boolean.TRUE)
                    .emailVerified(Boolean.FALSE)
                    .passwordChangedAt(LocalDateTime.now())
                    .build();

            user = userRepository.save(user);
        }

        String otp = otpService.createOtpChallenge(normalizedEmail, OtpPurpose.REGISTRATION, ipAddress);
        emailService.sendRegistrationOtp(normalizedEmail, user.getFullName(), otp);

        return OtpResponseDto.builder()
                .email(normalizedEmail)
                .emailVerified(false)
                .cooldownSeconds(60)
                .message("Registration initiated. Verification OTP sent to your email.")
                .build();
    }

    public OtpResponseDto register(RegisterRequest request) {
        return register(request, null);
    }

    @Transactional
    public void verifyRegistrationOtp(VerifyOtpRequest request) {
        String normalizedEmail = request.getEmail().toLowerCase().trim();

        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", request.getEmail()));

        if (Boolean.TRUE.equals(user.getEmailVerified())) {
            return;
        }

        otpService.verifyOtpChallenge(normalizedEmail, OtpPurpose.REGISTRATION, request.getOtp());

        user.setEmailVerified(Boolean.TRUE);
        userRepository.save(user);
    }

    @Transactional
    public OtpResponseDto resendRegistrationOtp(ResendOtpRequest request, String ipAddress) {
        String normalizedEmail = request.getEmail().toLowerCase().trim();

        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new BusinessRuleViolationException("No pending registration found for this email address."));

        if (Boolean.TRUE.equals(user.getEmailVerified())) {
            throw new BusinessRuleViolationException("Email address is already verified. Please sign in.");
        }

        String otp = otpService.createOtpChallenge(normalizedEmail, OtpPurpose.REGISTRATION, ipAddress);
        emailService.sendRegistrationOtp(normalizedEmail, user.getFullName(), otp);

        return OtpResponseDto.builder()
                .email(normalizedEmail)
                .emailVerified(false)
                .cooldownSeconds(60)
                .message("Verification code has been resent to your email.")
                .build();
    }

    @Transactional
    public OtpResponseDto forgotPassword(ForgotPasswordRequest request, String ipAddress) {
        String normalizedEmail = request.getEmail().toLowerCase().trim();

        Optional<User> userOpt = userRepository.findByEmail(normalizedEmail);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            if (Boolean.TRUE.equals(user.getIsActive()) && (user.getRole() != Role.STUDENT || Boolean.TRUE.equals(user.getEmailVerified()))) {
                String otp = otpService.createOtpChallenge(normalizedEmail, OtpPurpose.PASSWORD_RESET, ipAddress);
                emailService.sendPasswordResetOtp(normalizedEmail, user.getFullName(), otp);
            }
        }

        return OtpResponseDto.builder()
                .email(EmailServiceImpl.maskEmail(normalizedEmail))
                .cooldownSeconds(60)
                .message("If an eligible account exists with this email, a verification code has been sent.")
                .build();
    }

    @Transactional
    public ResetTokenResponseDto verifyResetOtp(VerifyOtpRequest request) {
        String normalizedEmail = request.getEmail().toLowerCase().trim();

        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new BusinessRuleViolationException("Invalid or expired password reset request."));

        if (Boolean.FALSE.equals(user.getIsActive())) {
            throw new DisabledException("Account has been deactivated. Please contact the administrator.");
        }

        otpService.verifyOtpChallenge(normalizedEmail, OtpPurpose.PASSWORD_RESET, request.getOtp());

        passwordResetTokenRepository.invalidateActiveTokensForUser(user.getId());

        byte[] tokenBytes = new byte[32];
        new SecureRandom().nextBytes(tokenBytes);
        String rawToken = HexFormat.of().formatHex(tokenBytes);
        String tokenHash = hashToken(rawToken);

        PasswordResetToken resetTokenEntity = PasswordResetToken.builder()
                .tokenHash(tokenHash)
                .user(user)
                .expiresAt(LocalDateTime.now().plusMinutes(15))
                .consumed(false)
                .build();

        passwordResetTokenRepository.save(resetTokenEntity);

        return new ResetTokenResponseDto(rawToken, normalizedEmail);
    }

    @Transactional
    public OtpResponseDto resendResetOtp(ResendOtpRequest request, String ipAddress) {
        String normalizedEmail = request.getEmail().toLowerCase().trim();

        Optional<User> userOpt = userRepository.findByEmail(normalizedEmail);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            if (Boolean.TRUE.equals(user.getIsActive()) && (user.getRole() != Role.STUDENT || Boolean.TRUE.equals(user.getEmailVerified()))) {
                String otp = otpService.createOtpChallenge(normalizedEmail, OtpPurpose.PASSWORD_RESET, ipAddress);
                emailService.sendPasswordResetOtp(normalizedEmail, user.getFullName(), otp);
            }
        }

        return OtpResponseDto.builder()
                .email(EmailServiceImpl.maskEmail(normalizedEmail))
                .cooldownSeconds(60)
                .message("If an eligible account exists with this email, a verification code has been sent.")
                .build();
    }

    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        String normalizedEmail = request.getEmail().toLowerCase().trim();
        String tokenHash = hashToken(request.getResetToken().trim());

        PasswordResetToken token = passwordResetTokenRepository.findByTokenHashAndConsumedFalse(tokenHash)
                .orElseThrow(() -> new BusinessRuleViolationException("Invalid or expired password reset authorization."));

        if (!token.getUser().getEmail().equalsIgnoreCase(normalizedEmail)) {
            throw new BusinessRuleViolationException("Invalid reset token for this email address.");
        }

        if (LocalDateTime.now().isAfter(token.getExpiresAt())) {
            token.setConsumed(true);
            passwordResetTokenRepository.save(token);
            throw new BusinessRuleViolationException("Password reset token has expired. Please initiate a new request.");
        }

        User user = token.getUser();
        if (Boolean.FALSE.equals(user.getIsActive())) {
            throw new DisabledException("Account has been deactivated. Please contact the administrator.");
        }

        if (request.getNewPassword() == null || request.getNewPassword().length() < 6) {
            throw new BusinessRuleViolationException("New password must be at least 6 characters in length.");
        }

        token.setConsumed(true);
        passwordResetTokenRepository.save(token);

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        user.setPasswordChangedAt(LocalDateTime.now());
        userRepository.save(user);

        otpChallengeRepository.invalidateActiveChallenges(normalizedEmail, OtpPurpose.PASSWORD_RESET);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        String normalizedEmail = request.getEmail().toLowerCase().trim();

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(normalizedEmail, request.getPassword())
        );

        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", request.getEmail()));

        if (Boolean.FALSE.equals(user.getIsActive())) {
            throw new DisabledException("Account has been deactivated. Please contact the administrator.");
        }

        if (user.getRole() == Role.STUDENT && Boolean.FALSE.equals(user.getEmailVerified())) {
            throw new BusinessRuleViolationException("Email address has not been verified. Please verify your email before logging in.");
        }

        String token = tokenProvider.generateToken(user);

        return AuthResponse.builder()
                .token(token)
                .tokenType("Bearer")
                .user(mapToUserDto(user))
                .build();
    }

    @Transactional
    public UserDto updateStudentProfile(Long id, StudentProfileUpdateRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));

        if (user.getRole() != Role.STUDENT) {
            throw new BusinessRuleViolationException("Only student profiles can be edited through this endpoint");
        }

        String normalizedEmail = request.getEmail().toLowerCase().trim();

        if (userRepository.existsByEmailAndIdNot(normalizedEmail, id)) {
            throw new BusinessRuleViolationException("Email '" + normalizedEmail + "' is already in use by another account");
        }

        user.setFullName(request.getFullName().trim());
        user.setEmail(normalizedEmail);
        user.setStudentId(request.getStudentId() != null && !request.getStudentId().trim().isEmpty() 
                ? request.getStudentId().trim() 
                : null);

        User savedUser = userRepository.save(user);
        return mapToUserDto(savedUser);
    }

    @Transactional
    public UserDto toggleStudentStatus(Long id, Boolean isActive) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));

        if (user.getRole() != Role.STUDENT) {
            throw new BusinessRuleViolationException("Account status can only be modified for student accounts");
        }

        if (isActive == null) {
            throw new BusinessRuleViolationException("Account status (isActive) must be provided");
        }

        user.setIsActive(isActive);
        User savedUser = userRepository.save(user);
        return mapToUserDto(savedUser);
    }

    public UserDto mapToUserDto(User user) {
        return UserDto.builder()
                .id(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .role(user.getRole())
                .studentId(user.getStudentId())
                .departmentId(user.getDepartment() != null ? user.getDepartment().getId() : null)
                .departmentName(user.getDepartment() != null ? user.getDepartment().getName() : null)
                .createdAt(user.getCreatedAt())
                .isActive(user.getIsActive() != null ? user.getIsActive() : Boolean.TRUE)
                .emailVerified(user.getEmailVerified() != null ? user.getEmailVerified() : (user.getRole() != Role.STUDENT || Boolean.TRUE))
                .build();
    }

    private String hashToken(String rawToken) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(rawToken.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (Exception e) {
            throw new RuntimeException("Error hashing token", e);
        }
    }
}
