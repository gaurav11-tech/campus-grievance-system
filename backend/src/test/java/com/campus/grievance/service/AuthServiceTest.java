package com.campus.grievance.service;

import com.campus.grievance.dto.AuthResponse;
import com.campus.grievance.dto.LoginRequest;
import com.campus.grievance.dto.OtpResponseDto;
import com.campus.grievance.dto.RegisterRequest;
import com.campus.grievance.dto.StudentProfileUpdateRequest;
import com.campus.grievance.dto.UserDto;
import com.campus.grievance.entity.OtpPurpose;
import com.campus.grievance.entity.Role;
import com.campus.grievance.entity.User;
import com.campus.grievance.exception.BusinessRuleViolationException;
import com.campus.grievance.exception.ResourceNotFoundException;
import com.campus.grievance.repository.DepartmentRepository;
import com.campus.grievance.repository.OtpChallengeRepository;
import com.campus.grievance.repository.PasswordResetTokenRepository;
import com.campus.grievance.repository.UserRepository;
import com.campus.grievance.security.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.DisabledException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private DepartmentRepository departmentRepository;

    @Mock
    private org.springframework.security.crypto.password.PasswordEncoder passwordEncoder;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtTokenProvider tokenProvider;

    @Mock
    private OtpService otpService;

    @Mock
    private EmailService emailService;

    @Mock
    private PasswordResetTokenRepository passwordResetTokenRepository;

    @Mock
    private OtpChallengeRepository otpChallengeRepository;

    @InjectMocks
    private AuthService authService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void register_Success_CreatesUnverifiedAccountAndSendsOtp() {
        RegisterRequest request = new RegisterRequest();
        request.setFullName("John Student");
        request.setEmail("john@campus.edu");
        request.setPassword("Password@123");
        request.setRole(Role.STUDENT);

        User savedUser = User.builder()
                .id(1L)
                .fullName("John Student")
                .email("john@campus.edu")
                .password("encoded_pass")
                .role(Role.STUDENT)
                .isActive(true)
                .emailVerified(false)
                .build();

        when(userRepository.findByEmail("john@campus.edu")).thenReturn(Optional.empty());
        when(passwordEncoder.encode(anyString())).thenReturn("encoded_pass");
        when(userRepository.save(any(User.class))).thenReturn(savedUser);
        when(otpService.createOtpChallenge(eq("john@campus.edu"), eq(OtpPurpose.REGISTRATION), any())).thenReturn("123456");

        OtpResponseDto response = authService.register(request);

        assertNotNull(response);
        assertEquals("john@campus.edu", response.getEmail());
        assertFalse(response.getEmailVerified());
        assertEquals(60, response.getCooldownSeconds());
        verify(emailService, times(1)).sendRegistrationOtp(eq("john@campus.edu"), eq("John Student"), eq("123456"));
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    void register_DuplicateEmail_ThrowsException() {
        RegisterRequest request = new RegisterRequest();
        request.setEmail("existing@campus.edu");

        User existing = User.builder()
                .email("existing@campus.edu")
                .emailVerified(true)
                .build();

        when(userRepository.findByEmail("existing@campus.edu")).thenReturn(Optional.of(existing));

        assertThrows(BusinessRuleViolationException.class, () -> authService.register(request));
    }

    @Test
    void login_Success_ActiveUser() {
        LoginRequest request = new LoginRequest("admin@campus.edu", "Password@123");

        User user = User.builder()
                .id(1L)
                .fullName("Admin")
                .email("admin@campus.edu")
                .role(Role.ADMIN)
                .isActive(true)
                .emailVerified(true)
                .build();

        when(userRepository.findByEmail("admin@campus.edu")).thenReturn(Optional.of(user));
        when(tokenProvider.generateToken(user)).thenReturn("mock_admin_token");

        AuthResponse response = authService.login(request);

        assertNotNull(response);
        assertEquals("mock_admin_token", response.getToken());
        assertEquals(Role.ADMIN, response.getUser().getRole());
        assertTrue(response.getUser().getIsActive());
    }

    @Test
    void login_UnverifiedUser_ThrowsException() {
        LoginRequest request = new LoginRequest("unverified@campus.edu", "Password@123");

        User user = User.builder()
                .id(5L)
                .fullName("Unverified Student")
                .email("unverified@campus.edu")
                .role(Role.STUDENT)
                .isActive(true)
                .emailVerified(false)
                .build();

        when(userRepository.findByEmail("unverified@campus.edu")).thenReturn(Optional.of(user));

        BusinessRuleViolationException ex = assertThrows(BusinessRuleViolationException.class, () -> authService.login(request));
        assertTrue(ex.getMessage().contains("verified"));
    }

    @Test
    void login_InactiveAccount_ThrowsDisabledException() {
        LoginRequest request = new LoginRequest("inactive.student@campus.edu", "Password@123");

        User user = User.builder()
                .id(2L)
                .fullName("Inactive Student")
                .email("inactive.student@campus.edu")
                .role(Role.STUDENT)
                .isActive(false)
                .emailVerified(true)
                .build();

        when(userRepository.findByEmail("inactive.student@campus.edu")).thenReturn(Optional.of(user));

        DisabledException exception = assertThrows(DisabledException.class, () -> authService.login(request));
        assertTrue(exception.getMessage().contains("deactivated"));
    }

    @Test
    void login_InactiveStaffAccount_ThrowsDisabledException() {
        LoginRequest request = new LoginRequest("inactive.staff@campus.edu", "Password@123");

        User staffUser = User.builder()
                .id(3L)
                .fullName("Inactive Staff")
                .email("inactive.staff@campus.edu")
                .role(Role.STAFF)
                .isActive(false)
                .emailVerified(true)
                .build();

        when(userRepository.findByEmail("inactive.staff@campus.edu")).thenReturn(Optional.of(staffUser));

        DisabledException exception = assertThrows(DisabledException.class, () -> authService.login(request));
        assertTrue(exception.getMessage().contains("deactivated"));
    }

    @Test
    void register_PrivilegeEscalationAttempt_ForcesStudentRole() {
        RegisterRequest request = new RegisterRequest();
        request.setFullName("Malicious User");
        request.setEmail("hacker@campus.edu");
        request.setPassword("Password@123");
        request.setRole(Role.ADMIN); // Attempt privilege escalation

        when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());
        when(passwordEncoder.encode(anyString())).thenReturn("encoded_pass");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(otpService.createOtpChallenge(anyString(), any(), any())).thenReturn("123456");

        OtpResponseDto response = authService.register(request);

        assertNotNull(response);
        verify(userRepository).save(argThat(u -> u.getRole() == Role.STUDENT));
    }

    @Test
    void updateStudentProfile_Success() {
        User existingStudent = User.builder()
                .id(10L)
                .fullName("Old Name")
                .email("student@campus.edu")
                .password("secure_password_hash")
                .role(Role.STUDENT)
                .studentId("STU-001")
                .isActive(true)
                .build();

        StudentProfileUpdateRequest request = new StudentProfileUpdateRequest(
                "Updated Name",
                "new.student@campus.edu",
                "STU-002"
        );

        when(userRepository.findById(10L)).thenReturn(Optional.of(existingStudent));
        when(userRepository.existsByEmailAndIdNot("new.student@campus.edu", 10L)).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserDto result = authService.updateStudentProfile(10L, request);

        assertNotNull(result);
        assertEquals("Updated Name", result.getFullName());
        assertEquals("new.student@campus.edu", result.getEmail());
        assertEquals("STU-002", result.getStudentId());
        assertEquals(Role.STUDENT, result.getRole());
        assertTrue(result.getIsActive());
        // Verify password hash was preserved on existing entity
        assertEquals("secure_password_hash", existingStudent.getPassword());
    }

    @Test
    void updateStudentProfile_SameEmail_Success() {
        User existingStudent = User.builder()
                .id(10L)
                .fullName("Alex Johnson")
                .email("alex@campus.edu")
                .password("hash")
                .role(Role.STUDENT)
                .studentId("STU-001")
                .isActive(true)
                .build();

        StudentProfileUpdateRequest request = new StudentProfileUpdateRequest(
                "Alex Johnson Updated",
                "alex@campus.edu", // keeping same email
                "STU-001"
        );

        when(userRepository.findById(10L)).thenReturn(Optional.of(existingStudent));
        when(userRepository.existsByEmailAndIdNot("alex@campus.edu", 10L)).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserDto result = authService.updateStudentProfile(10L, request);

        assertNotNull(result);
        assertEquals("Alex Johnson Updated", result.getFullName());
        assertEquals("alex@campus.edu", result.getEmail());
    }

    @Test
    void updateStudentProfile_DuplicateEmail_ThrowsException() {
        User existingStudent = User.builder()
                .id(10L)
                .fullName("Student A")
                .email("studenta@campus.edu")
                .role(Role.STUDENT)
                .build();

        StudentProfileUpdateRequest request = new StudentProfileUpdateRequest(
                "Student A",
                "taken@campus.edu",
                "STU-001"
        );

        when(userRepository.findById(10L)).thenReturn(Optional.of(existingStudent));
        when(userRepository.existsByEmailAndIdNot("taken@campus.edu", 10L)).thenReturn(true);

        BusinessRuleViolationException ex = assertThrows(BusinessRuleViolationException.class,
                () -> authService.updateStudentProfile(10L, request));
        assertTrue(ex.getMessage().contains("already in use"));
    }

    @Test
    void updateStudentProfile_NonexistentUser_ThrowsException() {
        StudentProfileUpdateRequest request = new StudentProfileUpdateRequest("Name", "email@campus.edu", "STU");
        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> authService.updateStudentProfile(999L, request));
    }

    @Test
    void updateStudentProfile_NonStudentRole_ThrowsException() {
        User staffUser = User.builder()
                .id(20L)
                .fullName("Staff Member")
                .email("staff@campus.edu")
                .role(Role.STAFF)
                .build();

        StudentProfileUpdateRequest request = new StudentProfileUpdateRequest("Name", "email@campus.edu", "STU");
        when(userRepository.findById(20L)).thenReturn(Optional.of(staffUser));

        BusinessRuleViolationException ex = assertThrows(BusinessRuleViolationException.class,
                () -> authService.updateStudentProfile(20L, request));
        assertTrue(ex.getMessage().contains("Only student profiles can be edited"));
    }

    @Test
    void toggleStudentStatus_DeactivateAndReactivate_Success() {
        User student = User.builder()
                .id(10L)
                .fullName("Student Name")
                .email("student@campus.edu")
                .role(Role.STUDENT)
                .isActive(true)
                .build();

        when(userRepository.findById(10L)).thenReturn(Optional.of(student));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // 1. Deactivate
        UserDto deactivated = authService.toggleStudentStatus(10L, false);
        assertNotNull(deactivated);
        assertFalse(deactivated.getIsActive());

        // 2. Reactivate
        UserDto reactivated = authService.toggleStudentStatus(10L, true);
        assertNotNull(reactivated);
        assertTrue(reactivated.getIsActive());
    }

    @Test
    void toggleStudentStatus_NonStudentRole_ThrowsException() {
        User adminUser = User.builder()
                .id(1L)
                .fullName("Admin")
                .role(Role.ADMIN)
                .isActive(true)
                .build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(adminUser));

        BusinessRuleViolationException ex = assertThrows(BusinessRuleViolationException.class,
                () -> authService.toggleStudentStatus(1L, false));
        assertTrue(ex.getMessage().contains("only be modified for student accounts"));
    }
}
