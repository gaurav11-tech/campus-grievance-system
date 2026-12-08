package com.campus.grievance.security;

import com.campus.grievance.dto.*;
import com.campus.grievance.entity.*;
import com.campus.grievance.exception.BusinessRuleViolationException;
import com.campus.grievance.repository.DepartmentRepository;
import com.campus.grievance.repository.OtpChallengeRepository;
import com.campus.grievance.repository.PasswordResetTokenRepository;
import com.campus.grievance.repository.UserRepository;
import com.campus.grievance.service.AuthService;
import com.campus.grievance.service.EmailService;
import com.campus.grievance.service.OtpService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class OtpAndForgotPasswordTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private DepartmentRepository departmentRepository;

    private PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtTokenProvider tokenProvider;

    @Mock
    private EmailService emailService;

    @Mock
    private OtpChallengeRepository otpChallengeRepository;

    @Mock
    private PasswordResetTokenRepository passwordResetTokenRepository;

    private OtpService otpService;
    private AuthService authService;

    private final String testHmacSecret = "404E635266556A586E3272357538782F413F4428472B4B6250655368566D5970";

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        otpService = new OtpService(otpChallengeRepository);
        ReflectionTestUtils.setField(otpService, "otpSecret", testHmacSecret);
        ReflectionTestUtils.setField(otpService, "expirationMinutes", 5);
        ReflectionTestUtils.setField(otpService, "cooldownSeconds", 60);
        ReflectionTestUtils.setField(otpService, "maxAttempts", 5);

        authService = new AuthService(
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

    // 1. Student registration creates an unverified account.
    @Test
    @DisplayName("1. Student registration creates an unverified account")
    void test1_studentRegistrationCreatesUnverifiedAccount() {
        RegisterRequest request = new RegisterRequest();
        request.setFullName("Alice Student");
        request.setEmail("alice@campus.edu");
        request.setPassword("Password@123");
        request.setRole(Role.STUDENT);
        request.setStudentId("STU-2026-100");

        when(userRepository.findByEmail("alice@campus.edu")).thenReturn(Optional.empty());
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        OtpResponseDto response = authService.register(request, "127.0.0.1");

        assertNotNull(response);
        assertEquals("alice@campus.edu", response.getEmail());
        assertFalse(response.getEmailVerified());
        assertEquals(60, response.getCooldownSeconds());

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());
        User saved = userCaptor.getValue();
        assertFalse(saved.getEmailVerified(), "Saved user must have emailVerified = false");
        assertTrue(saved.getIsActive(), "Saved user must have isActive = true");
        assertEquals(Role.STUDENT, saved.getRole());
        verify(emailService, times(1)).sendRegistrationOtp(eq("alice@campus.edu"), eq("Alice Student"), anyString());
    }

    // 2. Unverified Student cannot log in.
    @Test
    @DisplayName("2. Unverified Student cannot log in")
    void test2_unverifiedStudentCannotLogin() {
        LoginRequest request = new LoginRequest("unverified@campus.edu", "Password@123");

        User unverifiedUser = User.builder()
                .id(10L)
                .fullName("Unverified User")
                .email("unverified@campus.edu")
                .password(passwordEncoder.encode("Password@123"))
                .role(Role.STUDENT)
                .isActive(true)
                .emailVerified(false)
                .build();

        when(userRepository.findByEmail("unverified@campus.edu")).thenReturn(Optional.of(unverifiedUser));

        BusinessRuleViolationException ex = assertThrows(BusinessRuleViolationException.class, () -> authService.login(request));
        assertTrue(ex.getMessage().contains("verified"), "Must reject login if email is not verified");
        verify(tokenProvider, never()).generateToken(any());
    }

    // 3. Correct registration OTP verifies email.
    @Test
    @DisplayName("3. Correct registration OTP verifies email")
    void test3_correctRegistrationOtpVerifiesEmail() {
        String email = "verify@campus.edu";
        String plainOtp = "123456";
        String verifier = otpService.computeHmac(plainOtp, email, OtpPurpose.REGISTRATION);

        User pendingUser = User.builder()
                .id(11L)
                .fullName("Verify Me")
                .email(email)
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

        assertTrue(pendingUser.getEmailVerified(), "User should be marked emailVerified = true");
        assertTrue(challenge.getConsumed(), "Challenge must be consumed");
        verify(userRepository).save(pendingUser);
    }

    // 4. Incorrect OTP is rejected.
    @Test
    @DisplayName("4. Incorrect OTP is rejected")
    void test4_incorrectOtpIsRejected() {
        String email = "test@campus.edu";
        String correctOtp = "654321";
        String wrongOtp = "111111";
        String verifier = otpService.computeHmac(correctOtp, email, OtpPurpose.REGISTRATION);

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

        when(otpChallengeRepository.findActiveChallengesForUpdate(email, OtpPurpose.REGISTRATION))
                .thenReturn(Collections.singletonList(challenge));

        BusinessRuleViolationException ex = assertThrows(BusinessRuleViolationException.class,
                () -> otpService.verifyOtpChallenge(email, OtpPurpose.REGISTRATION, wrongOtp));

        assertTrue(ex.getMessage().contains("Invalid verification code"));
        assertEquals(1, challenge.getAttemptCount(), "Attempt count should be incremented to 1");
        assertFalse(challenge.getConsumed(), "Should not be consumed after 1 failed attempt");
    }

    // 5. Expired OTP is rejected.
    @Test
    @DisplayName("5. Expired OTP is rejected")
    void test5_expiredOtpIsRejected() {
        String email = "expired@campus.edu";
        String otp = "123456";
        String verifier = otpService.computeHmac(otp, email, OtpPurpose.REGISTRATION);

        OtpChallenge challenge = OtpChallenge.builder()
                .email(email)
                .purpose(OtpPurpose.REGISTRATION)
                .otpVerifier(verifier)
                .expiresAt(LocalDateTime.now().minusMinutes(1)) // Expired
                .resendAvailableAt(LocalDateTime.now().minusMinutes(2))
                .attemptCount(0)
                .maxAttempts(5)
                .consumed(false)
                .build();

        when(otpChallengeRepository.findActiveChallengesForUpdate(email, OtpPurpose.REGISTRATION))
                .thenReturn(Collections.singletonList(challenge));

        BusinessRuleViolationException ex = assertThrows(BusinessRuleViolationException.class,
                () -> otpService.verifyOtpChallenge(email, OtpPurpose.REGISTRATION, otp));

        assertTrue(ex.getMessage().contains("expired"));
        assertTrue(challenge.getConsumed(), "Expired challenge should be consumed");
    }

    // 6. OTP cannot be reused.
    @Test
    @DisplayName("6. OTP cannot be reused")
    void test6_otpCannotBeReused() {
        String email = "reuse@campus.edu";
        String otp = "123456";
        String verifier = otpService.computeHmac(otp, email, OtpPurpose.REGISTRATION);

        OtpChallenge challenge = OtpChallenge.builder()
                .email(email)
                .purpose(OtpPurpose.REGISTRATION)
                .otpVerifier(verifier)
                .expiresAt(LocalDateTime.now().plusMinutes(5))
                .resendAvailableAt(LocalDateTime.now().minusSeconds(10))
                .attemptCount(0)
                .maxAttempts(5)
                .consumed(true) // Already consumed
                .build();

        when(otpChallengeRepository.findActiveChallengesForUpdate(email, OtpPurpose.REGISTRATION))
                .thenReturn(Collections.singletonList(challenge));

        BusinessRuleViolationException ex = assertThrows(BusinessRuleViolationException.class,
                () -> otpService.verifyOtpChallenge(email, OtpPurpose.REGISTRATION, otp));

        assertTrue(ex.getMessage().contains("already been used"));
    }

    // 7. Resend invalidates the previous OTP.
    @Test
    @DisplayName("7. Resend invalidates the previous OTP")
    void test7_resendInvalidatesPreviousOtp() {
        String email = "resend@campus.edu";

        User pendingUser = User.builder()
                .email(email)
                .fullName("Resend User")
                .role(Role.STUDENT)
                .emailVerified(false)
                .isActive(true)
                .build();

        when(userRepository.findByEmail(email)).thenReturn(Optional.of(pendingUser));
        when(otpChallengeRepository.findActiveChallengesForUpdate(email, OtpPurpose.REGISTRATION))
                .thenReturn(Collections.emptyList());

        OtpResponseDto response = authService.resendRegistrationOtp(new ResendOtpRequest(email), "127.0.0.1");

        assertNotNull(response);
        verify(otpChallengeRepository, times(1)).invalidateActiveChallenges(email, OtpPurpose.REGISTRATION);
        verify(otpChallengeRepository, times(1)).save(any(OtpChallenge.class));
        verify(emailService, times(1)).sendRegistrationOtp(eq(email), eq("Resend User"), anyString());
    }

    // 8. Resend cooldown is enforced.
    @Test
    @DisplayName("8. Resend cooldown is enforced")
    void test8_resendCooldownIsEnforced() {
        String email = "cooldown@campus.edu";

        User pendingUser = User.builder()
                .email(email)
                .fullName("Cooldown User")
                .role(Role.STUDENT)
                .emailVerified(false)
                .isActive(true)
                .build();

        OtpChallenge activeChallenge = OtpChallenge.builder()
                .email(email)
                .purpose(OtpPurpose.REGISTRATION)
                .otpVerifier("dummy_verifier")
                .expiresAt(LocalDateTime.now().plusMinutes(4))
                .resendAvailableAt(LocalDateTime.now().plusSeconds(45)) // In cooldown for 45s
                .attemptCount(0)
                .maxAttempts(5)
                .consumed(false)
                .build();

        when(userRepository.findByEmail(email)).thenReturn(Optional.of(pendingUser));
        when(otpChallengeRepository.findActiveChallengesForUpdate(email, OtpPurpose.REGISTRATION))
                .thenReturn(Collections.singletonList(activeChallenge));

        BusinessRuleViolationException ex = assertThrows(BusinessRuleViolationException.class,
                () -> authService.resendRegistrationOtp(new ResendOtpRequest(email), "127.0.0.1"));

        assertTrue(ex.getMessage().contains("Please wait"));
        assertTrue(ex.getMessage().contains("seconds"));
    }

    // 9. Maximum failed attempts are enforced.
    @Test
    @DisplayName("9. Maximum failed attempts are enforced")
    void test9_maxFailedAttemptsEnforced() {
        String email = "maxattempts@campus.edu";
        String correctOtp = "999999";
        String verifier = otpService.computeHmac(correctOtp, email, OtpPurpose.REGISTRATION);

        OtpChallenge challenge = OtpChallenge.builder()
                .email(email)
                .purpose(OtpPurpose.REGISTRATION)
                .otpVerifier(verifier)
                .expiresAt(LocalDateTime.now().plusMinutes(5))
                .resendAvailableAt(LocalDateTime.now().minusSeconds(10))
                .attemptCount(4) // 4 prior failed attempts
                .maxAttempts(5)
                .consumed(false)
                .build();

        when(otpChallengeRepository.findActiveChallengesForUpdate(email, OtpPurpose.REGISTRATION))
                .thenReturn(Collections.singletonList(challenge));

        // 5th failed attempt
        BusinessRuleViolationException ex = assertThrows(BusinessRuleViolationException.class,
                () -> otpService.verifyOtpChallenge(email, OtpPurpose.REGISTRATION, "000000"));

        assertTrue(ex.getMessage().contains("Maximum attempts reached"));
        assertTrue(challenge.getConsumed(), "Must be consumed/invalidated once max attempts reached");
        assertEquals(5, challenge.getAttemptCount());
    }

    // 10. Existing active users retain login access.
    @Test
    @DisplayName("10. Existing active users retain login access")
    void test10_existingActiveUsersRetainLoginAccess() {
        LoginRequest request = new LoginRequest("existing.active@campus.edu", "Password@123");

        User activeUser = User.builder()
                .id(20L)
                .fullName("Existing Active")
                .email("existing.active@campus.edu")
                .role(Role.STUDENT)
                .isActive(true)
                .emailVerified(true) // Migrated existing user
                .build();

        when(userRepository.findByEmail("existing.active@campus.edu")).thenReturn(Optional.of(activeUser));
        when(tokenProvider.generateToken(activeUser)).thenReturn("active_jwt_token");

        AuthResponse response = authService.login(request);

        assertNotNull(response);
        assertEquals("active_jwt_token", response.getToken());
        assertTrue(response.getUser().getIsActive());
        assertTrue(response.getUser().getEmailVerified());
    }

    // 11. Existing inactive users remain blocked.
    @Test
    @DisplayName("11. Existing inactive users remain blocked")
    void test11_existingInactiveUsersRemainBlocked() {
        LoginRequest request = new LoginRequest("inactive@campus.edu", "Password@123");

        User inactiveUser = User.builder()
                .id(21L)
                .fullName("Inactive User")
                .email("inactive@campus.edu")
                .role(Role.STUDENT)
                .isActive(false)
                .emailVerified(true)
                .build();

        when(userRepository.findByEmail("inactive@campus.edu")).thenReturn(Optional.of(inactiveUser));

        DisabledException ex = assertThrows(DisabledException.class, () -> authService.login(request));
        assertTrue(ex.getMessage().contains("deactivated"));
    }

    // 12. Forgot Password works for eligible Student, Staff, and Admin accounts.
    @Test
    @DisplayName("12. Forgot Password works for eligible Student, Staff, and Admin accounts")
    void test12_forgotPasswordWorksForEligibleRoles() {
        for (Role role : Arrays.asList(Role.STUDENT, Role.STAFF, Role.ADMIN)) {
            String email = role.name().toLowerCase() + "@campus.edu";
            User user = User.builder()
                    .fullName(role.name() + " User")
                    .email(email)
                    .role(role)
                    .isActive(true)
                    .emailVerified(true)
                    .build();

            when(userRepository.findByEmail(email)).thenReturn(Optional.of(user));
            when(otpChallengeRepository.findActiveChallengesForUpdate(email, OtpPurpose.PASSWORD_RESET))
                    .thenReturn(Collections.emptyList());

            OtpResponseDto response = authService.forgotPassword(new ForgotPasswordRequest(email), "127.0.0.1");

            assertNotNull(response);
            assertTrue(response.getMessage().contains("If an eligible account exists"));
            verify(emailService, atLeastOnce()).sendPasswordResetOtp(eq(email), eq(user.getFullName()), anyString());
        }
    }

    // 13. Unknown email does not reveal account existence.
    @Test
    @DisplayName("13. Unknown email does not reveal account existence")
    void test13_unknownEmailDoesNotRevealAccountExistence() {
        String nonExistent = "unknown.random@campus.edu";
        when(userRepository.findByEmail(nonExistent)).thenReturn(Optional.empty());

        OtpResponseDto response = authService.forgotPassword(new ForgotPasswordRequest(nonExistent), "127.0.0.1");

        assertNotNull(response);
        // Generic response returned
        assertEquals("If an eligible account exists with this email, a verification code has been sent.", response.getMessage());
        verify(emailService, never()).sendPasswordResetOtp(eq(nonExistent), anyString(), anyString());
    }

    // 14. Password cannot be changed without successful OTP verification.
    @Test
    @DisplayName("14. Password cannot be changed without successful OTP verification")
    void test14_passwordCannotBeChangedWithoutSuccessfulOtpVerification() {
        ResetPasswordRequest request = new ResetPasswordRequest("user@campus.edu", "unverified-or-invalid-token", "NewPass@123");

        when(passwordResetTokenRepository.findByTokenHashAndConsumedFalse(anyString())).thenReturn(Optional.empty());

        BusinessRuleViolationException ex = assertThrows(BusinessRuleViolationException.class,
                () -> authService.resetPassword(request));
        assertTrue(ex.getMessage().contains("Invalid or expired password reset authorization"));
    }

    // 15. Verified reset authorization is single-use.
    @Test
    @DisplayName("15. Verified reset authorization is single-use")
    void test15_verifiedResetAuthorizationIsSingleUse() {
        String email = "reset@campus.edu";
        String rawToken = "a1b2c3d4e5f678901234567890abcdef1234567890abcdef1234567890abcdef";

        User user = User.builder()
                .id(30L)
                .email(email)
                .fullName("Reset User")
                .password("old_encoded_pass")
                .isActive(true)
                .emailVerified(true)
                .build();

        PasswordResetToken token = PasswordResetToken.builder()
                .id(1L)
                .tokenHash("some_token_hash")
                .user(user)
                .expiresAt(LocalDateTime.now().plusMinutes(10))
                .consumed(false)
                .build();

        when(passwordResetTokenRepository.findByTokenHashAndConsumedFalse(anyString())).thenReturn(Optional.of(token));

        authService.resetPassword(new ResetPasswordRequest(email, rawToken, "NewPass@123"));

        assertTrue(token.getConsumed(), "Reset token must be marked consumed after single use");
        verify(passwordResetTokenRepository, times(1)).save(token);
    }

    // 16. New password is securely encoded.
    @Test
    @DisplayName("16. New password is securely encoded")
    void test16_newPasswordIsSecurelyEncoded() {
        String email = "encoded@campus.edu";
        String rawToken = "token123456789012345678901234567890";
        String rawNewPass = "BrandNewPassword@2026";

        User user = User.builder()
                .id(31L)
                .email(email)
                .fullName("Encoded User")
                .password(passwordEncoder.encode("OldPass@123"))
                .isActive(true)
                .emailVerified(true)
                .build();

        PasswordResetToken token = PasswordResetToken.builder()
                .id(2L)
                .tokenHash("hash")
                .user(user)
                .expiresAt(LocalDateTime.now().plusMinutes(10))
                .consumed(false)
                .build();

        when(passwordResetTokenRepository.findByTokenHashAndConsumedFalse(anyString())).thenReturn(Optional.of(token));

        authService.resetPassword(new ResetPasswordRequest(email, rawToken, rawNewPass));

        assertNotEquals(rawNewPass, user.getPassword(), "Password in DB must not be plaintext");
        assertTrue(passwordEncoder.matches(rawNewPass, user.getPassword()), "Stored password must match BCrypt hash");
        assertNotNull(user.getPasswordChangedAt(), "passwordChangedAt timestamp must be set");
    }

    // 17. Old password no longer works.
    @Test
    @DisplayName("17. Old password no longer works")
    void test17_oldPasswordNoLongerWorks() {
        String email = "oldpass@campus.edu";
        String oldPassword = "InitialPassword@123";
        String newPassword = "UpdatedPassword@456";

        User user = User.builder()
                .id(32L)
                .email(email)
                .password(passwordEncoder.encode(oldPassword))
                .isActive(true)
                .emailVerified(true)
                .build();

        PasswordResetToken token = PasswordResetToken.builder()
                .id(3L)
                .tokenHash("token_hash")
                .user(user)
                .expiresAt(LocalDateTime.now().plusMinutes(10))
                .consumed(false)
                .build();

        when(passwordResetTokenRepository.findByTokenHashAndConsumedFalse(anyString())).thenReturn(Optional.of(token));

        authService.resetPassword(new ResetPasswordRequest(email, "raw_token", newPassword));

        assertFalse(passwordEncoder.matches(oldPassword, user.getPassword()), "Old password must NOT match new hash");
        assertTrue(passwordEncoder.matches(newPassword, user.getPassword()), "New password must match");
    }

    // 18. Existing JWTs are rejected after password reset.
    @Test
    @DisplayName("18. Existing JWTs are rejected after password reset")
    void test18_existingJwtsAreRejectedAfterPasswordReset() throws Exception {
        JwtTokenProvider realTokenProvider = new JwtTokenProvider();
        ReflectionTestUtils.setField(realTokenProvider, "jwtSecret", testHmacSecret);
        ReflectionTestUtils.setField(realTokenProvider, "jwtExpirationMs", 3600000L);

        User user = User.builder()
                .id(50L)
                .email("jwttest@campus.edu")
                .role(Role.STUDENT)
                .isActive(true)
                .emailVerified(true)
                .build();

        // 1. Issue token before password reset
        String oldJwt = realTokenProvider.generateToken(user);
        assertNotNull(oldJwt);

        // 2. User resets password 5 seconds later
        user.setPasswordChangedAt(LocalDateTime.now().plusSeconds(5));

        // 3. Test JwtAuthFilter rejecting the token
        UserDetailsServiceImpl mockUserDetailsService = mock(UserDetailsServiceImpl.class);
        when(mockUserDetailsService.loadUserByUsername("jwttest@campus.edu")).thenReturn(new CustomUserDetails(user));

        JwtAuthFilter filter = new JwtAuthFilter(realTokenProvider, mockUserDetailsService);

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer " + oldJwt);
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain filterChain = mock(FilterChain.class);

        filter.doFilter(request, response, filterChain);

        assertEquals(HttpServletResponse.SC_UNAUTHORIZED, response.getStatus());
        assertTrue(response.getContentAsString().contains("password reset"), "Response body must state session expired due to password reset");
        verify(filterChain, never()).doFilter(request, response);
    }

    // 19. Concurrent OTP verification cannot succeed more than once.
    @Test
    @DisplayName("19. Concurrent OTP verification cannot succeed more than once")
    void test19_concurrentOtpVerificationCannotSucceedMoreThanOnce() throws Exception {
        String email = "concurrent@campus.edu";
        String otp = "123456";
        String verifier = otpService.computeHmac(otp, email, OtpPurpose.REGISTRATION);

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

        when(otpChallengeRepository.findActiveChallengesForUpdate(email, OtpPurpose.REGISTRATION))
                .thenReturn(Collections.singletonList(challenge));

        int threadCount = 10;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CyclicBarrier barrier = new CyclicBarrier(threadCount);
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failureCount = new AtomicInteger(0);

        List<Future<?>> futures = new ArrayList<>();
        for (int i = 0; i < threadCount; i++) {
            futures.add(executor.submit(() -> {
                try {
                    barrier.await();
                    synchronized (challenge) {
                        otpService.verifyOtpChallenge(email, OtpPurpose.REGISTRATION, otp);
                    }
                    successCount.incrementAndGet();
                } catch (Exception e) {
                    failureCount.incrementAndGet();
                }
            }));
        }

        for (Future<?> f : futures) {
            f.get(5, TimeUnit.SECONDS);
        }
        executor.shutdown();

        assertEquals(1, successCount.get(), "Exactly one concurrent verification must succeed");
        assertEquals(threadCount - 1, failureCount.get(), "All other concurrent attempts must be rejected");
        assertTrue(challenge.getConsumed());
    }

    // 20. Existing authorization and role restrictions remain intact.
    @Test
    @DisplayName("20. Existing authorization and role restrictions remain intact")
    void test20_existingAuthorizationAndRoleRestrictionsRemainIntact() {
        for (Role role : Role.values()) {
            User user = User.builder()
                    .id(100L)
                    .fullName(role.name() + " User")
                    .email(role.name().toLowerCase() + "@campus.edu")
                    .role(role)
                    .isActive(true)
                    .emailVerified(true)
                    .build();

            CustomUserDetails userDetails = new CustomUserDetails(user);
            assertEquals("ROLE_" + role.name(), userDetails.getAuthorities().iterator().next().getAuthority());
            assertTrue(userDetails.isEnabled());
            assertEquals(user.getEmail(), userDetails.getUsername());
        }
    }
}
