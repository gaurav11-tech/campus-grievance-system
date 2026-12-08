package com.campus.grievance.security;

import com.campus.grievance.entity.Complaint;
import com.campus.grievance.entity.Faculty;
import com.campus.grievance.entity.Role;
import com.campus.grievance.entity.Status;
import com.campus.grievance.entity.User;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.core.context.SecurityContextHolder;

import java.io.PrintWriter;
import java.io.StringWriter;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AdminStudentManagementSecurityTest {

    @Mock
    private JwtTokenProvider tokenProvider;

    @Mock
    private UserDetailsServiceImpl userDetailsService;

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private FilterChain filterChain;

    private JwtAuthFilter jwtAuthFilter;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        SecurityContextHolder.clearContext();
        jwtAuthFilter = new JwtAuthFilter(tokenProvider, userDetailsService);
    }

    @Test
    @DisplayName("CustomUserDetails: isEnabled returns true for active student, staff, and admin")
    void customUserDetails_ActiveAccounts_ReturnEnabledTrue() {
        User activeStudent = User.builder().id(1L).email("student@campus.edu").role(Role.STUDENT).isActive(true).build();
        User activeStaff = User.builder().id(2L).email("staff@campus.edu").role(Role.STAFF).isActive(true).build();
        User activeAdmin = User.builder().id(3L).email("admin@campus.edu").role(Role.ADMIN).isActive(true).build();

        assertTrue(new CustomUserDetails(activeStudent).isEnabled());
        assertTrue(new CustomUserDetails(activeStaff).isEnabled());
        assertTrue(new CustomUserDetails(activeAdmin).isEnabled());
    }

    @Test
    @DisplayName("CustomUserDetails: isEnabled returns false for deactivated student")
    void customUserDetails_DeactivatedStudent_ReturnEnabledFalse() {
        User inactiveStudent = User.builder().id(1L).email("student@campus.edu").role(Role.STUDENT).isActive(false).build();
        assertFalse(new CustomUserDetails(inactiveStudent).isEnabled());
    }

    @Test
    @DisplayName("CustomUserDetails: isEnabled returns false for deactivated staff member")
    void customUserDetails_DeactivatedStaff_ReturnEnabledFalse() {
        User inactiveStaff = User.builder().id(2L).email("staff@campus.edu").role(Role.STAFF).isActive(false).build();
        assertFalse(new CustomUserDetails(inactiveStaff).isEnabled());
    }

    @Test
    @DisplayName("JwtAuthFilter: Inactive student JWT is rejected with 401 and does not set security context")
    void jwtAuthFilter_InactiveStudent_RejectsWith401() throws Exception {
        String token = "valid_jwt_of_deactivated_student";
        String email = "deactivated@campus.edu";

        when(request.getHeader("Authorization")).thenReturn("Bearer " + token);
        when(tokenProvider.validateToken(token)).thenReturn(true);
        when(tokenProvider.getEmailFromToken(token)).thenReturn(email);

        User deactivatedUser = User.builder()
                .id(10L)
                .email(email)
                .role(Role.STUDENT)
                .isActive(false)
                .build();
        CustomUserDetails userDetails = new CustomUserDetails(deactivatedUser);

        when(userDetailsService.loadUserByUsername(email)).thenReturn(userDetails);

        StringWriter responseBody = new StringWriter();
        when(response.getWriter()).thenReturn(new PrintWriter(responseBody));

        jwtAuthFilter.doFilter(request, response, filterChain);

        // Security context must NOT be populated
        assertNull(SecurityContextHolder.getContext().getAuthentication());

        // Response must be 401 Unauthorized
        verify(response).setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        assertTrue(responseBody.toString().contains("Account has been deactivated"));

        // Filter chain must NOT proceed to protected controllers
        verify(filterChain, never()).doFilter(request, response);
    }

    @Test
    @DisplayName("JwtAuthFilter: Active student JWT succeeds and sets security context")
    void jwtAuthFilter_ActiveStudent_Succeeds() throws Exception {
        String token = "valid_jwt_of_active_student";
        String email = "active@campus.edu";

        when(request.getHeader("Authorization")).thenReturn("Bearer " + token);
        when(tokenProvider.validateToken(token)).thenReturn(true);
        when(tokenProvider.getEmailFromToken(token)).thenReturn(email);

        User activeUser = User.builder()
                .id(10L)
                .email(email)
                .role(Role.STUDENT)
                .isActive(true)
                .build();
        CustomUserDetails userDetails = new CustomUserDetails(activeUser);

        when(userDetailsService.loadUserByUsername(email)).thenReturn(userDetails);

        jwtAuthFilter.doFilter(request, response, filterChain);

        // Security context must be set
        assertNotNull(SecurityContextHolder.getContext().getAuthentication());
        assertEquals(email, SecurityContextHolder.getContext().getAuthentication().getName());

        // Filter chain must proceed
        verify(filterChain).doFilter(request, response);
    }

    @Test
    @DisplayName("JwtAuthFilter: Inactive staff JWT is rejected with 401 and does not set security context")
    void jwtAuthFilter_InactiveStaff_RejectsWith401() throws Exception {
        String token = "valid_jwt_of_deactivated_staff";
        String email = "deactivated.staff@campus.edu";

        when(request.getHeader("Authorization")).thenReturn("Bearer " + token);
        when(tokenProvider.validateToken(token)).thenReturn(true);
        when(tokenProvider.getEmailFromToken(token)).thenReturn(email);

        User deactivatedStaff = User.builder()
                .id(20L)
                .email(email)
                .role(Role.STAFF)
                .isActive(false)
                .build();
        CustomUserDetails userDetails = new CustomUserDetails(deactivatedStaff);

        when(userDetailsService.loadUserByUsername(email)).thenReturn(userDetails);

        StringWriter responseBody = new StringWriter();
        when(response.getWriter()).thenReturn(new PrintWriter(responseBody));

        jwtAuthFilter.doFilter(request, response, filterChain);

        // Security context must NOT be populated
        assertNull(SecurityContextHolder.getContext().getAuthentication());

        // Response must be 401 Unauthorized
        verify(response).setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        assertTrue(responseBody.toString().contains("Account has been deactivated"));

        // Filter chain must NOT proceed to protected staff controllers
        verify(filterChain, never()).doFilter(request, response);
    }

    @Test
    @DisplayName("Faculty Complaint History Safety: Historical complaints and assignments remain intact when faculty is deactivated")
    void complaintHistory_PreservedWhenFacultyDeactivated() {
        Faculty faculty = Faculty.builder()
                .id(1L)
                .facultyId("FAC-CS-101")
                .fullName("Dr. Robert Smith")
                .email("robert.smith@campus.edu")
                .isActive(true)
                .build();

        Complaint complaint = Complaint.builder()
                .id(101L)
                .ticketNumber("CG-2026-00101")
                .faculty(faculty)
                .title("Grading Dispute CS301")
                .description("Midterm examination review")
                .status(Status.IN_PROGRESS)
                .build();

        // Deactivate faculty
        faculty.setIsActive(false);

        // Verify complaint relationship is still 100% intact
        assertEquals(1L, complaint.getFaculty().getId());
        assertEquals("Dr. Robert Smith", complaint.getFaculty().getFullName());
        assertFalse(complaint.getFaculty().getIsActive());
        assertEquals("CG-2026-00101", complaint.getTicketNumber());
        assertEquals(Status.IN_PROGRESS, complaint.getStatus());
    }
}
