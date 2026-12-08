package com.campus.grievance.controller;

import com.campus.grievance.dto.ApiResponse;
import com.campus.grievance.dto.StudentProfileUpdateRequest;
import com.campus.grievance.dto.UserDto;
import com.campus.grievance.dto.UserStatusUpdateRequest;
import com.campus.grievance.entity.Role;
import com.campus.grievance.service.AdminAnalyticsService;
import com.campus.grievance.service.AuthService;
import com.campus.grievance.service.ComplaintService;
import com.campus.grievance.repository.UserRepository;
import com.campus.grievance.scheduler.SLAEscalationScheduler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AdminUserManagementControllerTest {

    @Mock
    private AdminAnalyticsService analyticsService;

    @Mock
    private ComplaintService complaintService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private AuthService authService;

    @Mock
    private SLAEscalationScheduler escalationScheduler;

    private AdminController adminController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        adminController = new AdminController(
                analyticsService,
                complaintService,
                userRepository,
                authService,
                escalationScheduler
        );
    }

    @Test
    @DisplayName("AdminController.updateStudentProfile returns 200 with updated student details")
    void updateStudentProfile_Success() {
        StudentProfileUpdateRequest request = new StudentProfileUpdateRequest("Alex New", "alex.new@campus.edu", "STU-999");
        UserDto updatedDto = UserDto.builder()
                .id(10L)
                .fullName("Alex New")
                .email("alex.new@campus.edu")
                .role(Role.STUDENT)
                .studentId("STU-999")
                .isActive(true)
                .build();

        when(authService.updateStudentProfile(10L, request)).thenReturn(updatedDto);

        ResponseEntity<ApiResponse<UserDto>> response = adminController.updateStudentProfile(10L, request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().isSuccess());
        assertEquals("Alex New", response.getBody().getData().getFullName());
        assertEquals("alex.new@campus.edu", response.getBody().getData().getEmail());
        verify(authService).updateStudentProfile(10L, request);
    }

    @Test
    @DisplayName("AdminController.toggleStudentStatus returns 200 when deactivating student")
    void toggleStudentStatus_Deactivate_Success() {
        UserStatusUpdateRequest request = new UserStatusUpdateRequest(false);
        UserDto deactivatedDto = UserDto.builder()
                .id(10L)
                .fullName("Alex Student")
                .email("alex@campus.edu")
                .role(Role.STUDENT)
                .isActive(false)
                .build();

        when(authService.toggleStudentStatus(10L, false)).thenReturn(deactivatedDto);

        ResponseEntity<ApiResponse<UserDto>> response = adminController.toggleStudentStatus(10L, request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().isSuccess());
        assertFalse(response.getBody().getData().getIsActive());
        assertTrue(response.getBody().getMessage().contains("deactivated"));
        verify(authService).toggleStudentStatus(10L, false);
    }

    @Test
    @DisplayName("AdminController.toggleStudentStatus returns 200 when activating student")
    void toggleStudentStatus_Activate_Success() {
        UserStatusUpdateRequest request = new UserStatusUpdateRequest(true);
        UserDto activatedDto = UserDto.builder()
                .id(10L)
                .fullName("Alex Student")
                .email("alex@campus.edu")
                .role(Role.STUDENT)
                .isActive(true)
                .build();

        when(authService.toggleStudentStatus(10L, true)).thenReturn(activatedDto);

        ResponseEntity<ApiResponse<UserDto>> response = adminController.toggleStudentStatus(10L, request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().isSuccess());
        assertTrue(response.getBody().getData().getIsActive());
        assertTrue(response.getBody().getMessage().contains("activated"));
        verify(authService).toggleStudentStatus(10L, true);
    }
}
