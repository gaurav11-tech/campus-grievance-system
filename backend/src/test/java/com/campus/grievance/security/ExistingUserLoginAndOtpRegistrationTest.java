package com.campus.grievance.security;

import com.campus.grievance.config.UserVerificationDataInitializer;
import com.campus.grievance.dto.*;
import com.campus.grievance.entity.OtpChallenge;
import com.campus.grievance.entity.OtpPurpose;
import com.campus.grievance.entity.Role;
import com.campus.grievance.entity.User;
import com.campus.grievance.exception.BusinessRuleViolationException;
import com.campus.grievance.repository.DepartmentRepository;
import com.campus.grievance.repository.OtpChallengeRepository;
import com.campus.grievance.repository.PasswordResetTokenRepository;
import com.campus.grievance.repository.UserRepository;
import com.campus.grievance.service.AuthService;
import com.campus.grievance.service.EmailService;
import com.campus.grievance.service.OtpService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

public class ExistingUserLoginAndOtpRegistrationTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private DepartmentRepository departmentRepository;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtTokenProvider tokenProvider;

    @Mock
    private OtpChallengeRepository otpChallengeRepository;

    @Mock
    private PasswordResetTokenRepository passwordResetTokenRepository;

    @Mock
    private EmailService emailService;

    @Mock
    private JdbcTemplate jdbcTemplate;

    private PasswordEncoder passwordEncoder;
    private OtpService otpService;
    private AuthService authService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        this.passwordEncoder = new BCryptPasswordEncoder();
        this.otpService = new OtpService(otpChallengeRepository);
        ReflectionTestUtils.setField(otpService, "otpSecret", "404E635266556A586E3272357538782F413F4428472B4B6250655368566D5970");
        ReflectionTestUtils.setField(otpService, "expirationMinutes", 5);
        ReflectionTestUtils.setField(otpService, "cooldownSeconds", 60);
        ReflectionTestUtils.setField(otpService, "maxAttempts", 5);

        this.authService = new AuthService(
                userRepository,
                departmentRepository,
                passwordEncoder,
                authenticationManager,
                tokenProvider,
                otpService,
                emailService,
                passwordResetTokenRepository,
                otpChallengeRepository
        );
    }

    @Test
    @DisplayName("1. Existing Student login using email and password succeeds without OTP")
    void test1_existingStudentLoginSucceedsWithoutOtp() {
        String email = "alex.student@campus.edu";
        String password = "Password@123";

        User student = User.builder()
                .id(6L)
                .fullName("Alex Johnson")
                .email(email)
                .password(passwordEncoder.encode(password))
                .role(Role.STUDENT)
                .isActive(true)
                .emailVerified(true)
                .build();

        when(userRepository.findByEmail(email)).thenReturn(Optional.of(student));
        when(tokenProvider.generateToken(student)).thenReturn("jwt.student.token");

        AuthResponse response = authService.login(new LoginRequest(email, password));

        assertNotNull(response);
        assertEquals("jwt.student.token", response.getToken());
        assertEquals("Bearer", response.getTokenType());
        assertEquals(Role.STUDENT, response.getUser().getRole());
        assertTrue(response.getUser().getEmailVerified());
        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
    }

    @Test
    @DisplayName("2. Existing Staff login using email and password succeeds without OTP")
    void test2_existingStaffLoginSucceedsWithoutOtp() {
        String email = "staff.infra@campus.edu";
        String password = "Password@123";

        User staff = User.builder()
                .id(5L)
                .fullName("Engineer David Infra Head")
                .email(email)
                .password(passwordEncoder.encode(password))
                .role(Role.STAFF)
                .isActive(true)
                .emailVerified(true)
                .build();

        when(userRepository.findByEmail(email)).thenReturn(Optional.of(staff));
        when(tokenProvider.generateToken(staff)).thenReturn("jwt.staff.token");

        AuthResponse response = authService.login(new LoginRequest(email, password));

        assertNotNull(response);
        assertEquals("jwt.staff.token", response.getToken());
        assertEquals(Role.STAFF, response.getUser().getRole());
        assertTrue(response.getUser().getEmailVerified());
        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
    }

    @Test
    @DisplayName("3. Existing Admin login using email and password succeeds without OTP")
    void test3_existingAdminLoginSucceedsWithoutOtp() {
        String email = "admin@campus.edu";
        String password = "Password@123";

        User admin = User.builder()
                .id(1L)
                .fullName("System Administrator")
                .email(email)
                .password(passwordEncoder.encode(password))
                .role(Role.ADMIN)
                .isActive(true)
                .emailVerified(true)
                .build();

        when(userRepository.findByEmail(email)).thenReturn(Optional.of(admin));
        when(tokenProvider.generateToken(admin)).thenReturn("jwt.admin.token");

        AuthResponse response = authService.login(new LoginRequest(email, password));

        assertNotNull(response);
        assertEquals("jwt.admin.token", response.getToken());
        assertEquals(Role.ADMIN, response.getUser().getRole());
        assertTrue(response.getUser().getEmailVerified());
        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
    }

    @Test
    @DisplayName("4. New Student registration requires OTP verification")
    void test4_newStudentRegistrationRequiresOtp() {
        RegisterRequest request = new RegisterRequest();
        request.setFullName("Brand New Student");
        request.setEmail("new.student@campus.edu");
        request.setPassword("NewPass@123");
        request.setStudentId("STU-NEW-001");

        when(userRepository.findByEmail("new.student@campus.edu")).thenReturn(Optional.empty());
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        OtpResponseDto response = authService.register(request, "127.0.0.1");

        assertNotNull(response);
        assertEquals("new.student@campus.edu", response.getEmail());
        assertFalse(response.getEmailVerified(), "New registration must have emailVerified = false");
        assertEquals(60, response.getCooldownSeconds());

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());
        User savedUser = userCaptor.getValue();
        assertFalse(savedUser.getEmailVerified(), "Saved user in DB must have emailVerified = false");
        assertEquals(Role.STUDENT, savedUser.getRole());

        verify(emailService).sendRegistrationOtp(eq("new.student@campus.edu"), eq("Brand New Student"), anyString());
    }

    @Test
    @DisplayName("5. New Student login before OTP verification is blocked")
    void test5_newStudentLoginBeforeOtpVerificationIsBlocked() {
        String email = "unverified.new@campus.edu";
        String password = "Password@123";

        User unverifiedUser = User.builder()
                .id(99L)
                .fullName("Unverified New Student")
                .email(email)
                .password(passwordEncoder.encode(password))
                .role(Role.STUDENT)
                .isActive(true)
                .emailVerified(false)
                .build();

        when(userRepository.findByEmail(email)).thenReturn(Optional.of(unverifiedUser));

        BusinessRuleViolationException ex = assertThrows(BusinessRuleViolationException.class,
                () -> authService.login(new LoginRequest(email, password)));

        assertTrue(ex.getMessage().toLowerCase().contains("verified"));
        verify(tokenProvider, never()).generateToken(any());
    }

    @Test
    @DisplayName("6. New Student login after successful OTP verification succeeds")
    void test6_newStudentLoginAfterOtpVerificationSucceeds() {
        String email = "verified.student@campus.edu";
        String password = "Password@123";
        String plainOtp = "654321";

        String verifier = otpService.computeHmac(plainOtp, email, OtpPurpose.REGISTRATION);

        User pendingUser = User.builder()
                .id(100L)
                .fullName("Pending Student")
                .email(email)
                .password(passwordEncoder.encode(password))
                .role(Role.STUDENT)
                .isActive(true)
                .emailVerified(false)
                .build();

        OtpChallenge challenge = OtpChallenge.builder()
                .email(email)
                .purpose(OtpPurpose.REGISTRATION)
                .otpVerifier(verifier)
                .expiresAt(LocalDateTime.now().plusMinutes(5))
                .resendAvailableAt(LocalDateTime.now().minusSeconds(10))
                .attemptCount(0)
                .maxAttempts(5)
                .consumed(false)
                .build();

        when(userRepository.findByEmail(email)).thenReturn(Optional.of(pendingUser));
        when(otpChallengeRepository.findActiveChallengesForUpdate(email, OtpPurpose.REGISTRATION))
                .thenReturn(Collections.singletonList(challenge));

        authService.verifyRegistrationOtp(new VerifyOtpRequest(email, plainOtp));

        assertTrue(pendingUser.getEmailVerified(), "User should be marked verified");
        assertTrue(challenge.getConsumed(), "Challenge must be consumed");
        verify(userRepository).save(pendingUser);

        when(tokenProvider.generateToken(pendingUser)).thenReturn("jwt.newstudent.verified");
        AuthResponse loginResponse = authService.login(new LoginRequest(email, password));

        assertNotNull(loginResponse);
        assertEquals("jwt.newstudent.verified", loginResponse.getToken());
        assertTrue(loginResponse.getUser().getEmailVerified());
    }

    @Test
    @DisplayName("7. Forgot Password OTP generation, verification, and reset continue working")
    void test7_forgotPasswordAndResetFlowContinuesWorking() {
        String email = "student.reset@campus.edu";
        String plainOtp = "888999";
        String verifier = otpService.computeHmac(plainOtp, email, OtpPurpose.PASSWORD_RESET);

        User user = User.builder()
                .id(101L)
                .fullName("Reset Tester")
                .email(email)
                .password(passwordEncoder.encode("OldPass@123"))
                .role(Role.STUDENT)
                .isActive(true)
                .emailVerified(true)
                .build();

        when(userRepository.findByEmail(email)).thenReturn(Optional.of(user));
        when(otpChallengeRepository.findActiveChallengesForUpdate(email, OtpPurpose.PASSWORD_RESET))
                .thenReturn(Collections.emptyList());

        OtpResponseDto forgotResponse = authService.forgotPassword(new ForgotPasswordRequest(email), "127.0.0.1");
        assertNotNull(forgotResponse);
        verify(emailService).sendPasswordResetOtp(eq(email), eq("Reset Tester"), anyString());

        OtpChallenge challenge = OtpChallenge.builder()
                .email(email)
                .purpose(OtpPurpose.PASSWORD_RESET)
                .otpVerifier(verifier)
                .expiresAt(LocalDateTime.now().plusMinutes(5))
                .resendAvailableAt(LocalDateTime.now().minusSeconds(10))
                .attemptCount(0)
                .maxAttempts(5)
                .consumed(false)
                .build();

        when(otpChallengeRepository.findActiveChallengesForUpdate(email, OtpPurpose.PASSWORD_RESET))
                .thenReturn(Collections.singletonList(challenge));

        ResetTokenResponseDto resetResponse = authService.verifyResetOtp(new VerifyOtpRequest(email, plainOtp));
        assertNotNull(resetResponse);
        assertNotNull(resetResponse.getResetToken());
        assertEquals(email, resetResponse.getEmail());
        assertTrue(challenge.getConsumed());
    }

    @Test
    @DisplayName("8. UserVerificationDataInitializer runs startup migration query safely")
    void test8_userVerificationDataInitializerRunsStartupMigrationSafely() {
        when(jdbcTemplate.update(anyString())).thenReturn(5);

        UserVerificationDataInitializer initializer = new UserVerificationDataInitializer(jdbcTemplate);
        initializer.run(new DefaultApplicationArguments(new String[0]));

        ArgumentCaptor<String> sqlCaptor = ArgumentCaptor.forClass(String.class);
        verify(jdbcTemplate).update(sqlCaptor.capture());
        String sql = sqlCaptor.getValue();
        assertTrue(sql.contains("role IN ('STAFF', 'ADMIN')"));
        assertTrue(sql.contains("id <= 19"));
        assertTrue(sql.contains("created_at < '2026-10-26 00:00:00'"));
    }
}
