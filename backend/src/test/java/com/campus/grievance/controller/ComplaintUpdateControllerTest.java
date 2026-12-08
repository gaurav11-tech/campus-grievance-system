package com.campus.grievance.controller;

import com.campus.grievance.dto.ApiResponse;
import com.campus.grievance.dto.ComplaintUpdateCreateRequest;
import com.campus.grievance.dto.ComplaintUpdateDto;
import com.campus.grievance.dto.UpdateAttachmentDto;
import com.campus.grievance.entity.*;
import com.campus.grievance.exception.BusinessRuleViolationException;
import com.campus.grievance.exception.ResourceNotFoundException;
import com.campus.grievance.exception.UnauthorizedException;
import com.campus.grievance.security.CustomUserDetails;
import com.campus.grievance.service.ComplaintService;
import com.campus.grievance.service.ComplaintUpdateService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class ComplaintUpdateControllerTest {

    @Mock
    private ComplaintService complaintService;

    @Mock
    private ComplaintUpdateService complaintUpdateService;

    private ComplaintController complaintController;
    private StaffController staffController;

    private User student;
    private User staff;
    private CustomUserDetails studentDetails;
    private CustomUserDetails staffDetails;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        complaintController = new ComplaintController(complaintService, complaintUpdateService);
        staffController = new StaffController(complaintService, complaintUpdateService);

        student = User.builder()
                .id(10L)
                .fullName("Student User")
                .email("student@campus.edu")
                .role(Role.STUDENT)
                .build();

        staff = User.builder()
                .id(20L)
                .fullName("Staff User")
                .email("staff@campus.edu")
                .role(Role.STAFF)
                .build();

        studentDetails = new CustomUserDetails(student);
        staffDetails = new CustomUserDetails(staff);
    }

    @Test
    void getComplaintUpdates_AsStudent_ReturnsUpdatesList() {
        ComplaintUpdateDto updateDto = ComplaintUpdateDto.builder()
                .id(1L)
                .complaintId(100L)
                .userId(20L)
                .userName("Staff User")
                .userRole("STAFF")
                .updateType(UpdateType.PUBLIC_UPDATE)
                .message("Issue inspected")
                .isInternal(false)
                .createdAt(LocalDateTime.now())
                .build();

        when(complaintUpdateService.getComplaintUpdates(eq(100L), any(User.class)))
                .thenReturn(List.of(updateDto));

        ResponseEntity<ApiResponse<List<ComplaintUpdateDto>>> response =
                complaintController.getComplaintUpdates(100L, studentDetails);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().isSuccess());
        assertEquals(1, response.getBody().getData().size());
        assertEquals("Issue inspected", response.getBody().getData().get(0).getMessage());
    }

    @Test
    void getComplaintUpdates_UnauthorizedUser_ThrowsException() {
        when(complaintUpdateService.getComplaintUpdates(eq(100L), any(User.class)))
                .thenThrow(new UnauthorizedException("You are not authorized to access updates for this complaint"));

        assertThrows(UnauthorizedException.class, () ->
                complaintController.getComplaintUpdates(100L, studentDetails)
        );
    }

    @Test
    void createStaffUpdateJson_AsStaff_ReturnsCreatedUpdate() {
        ComplaintUpdateCreateRequest request = new ComplaintUpdateCreateRequest(UpdateType.PUBLIC_UPDATE, "Parts arrived", false);

        ComplaintUpdateDto createdDto = ComplaintUpdateDto.builder()
                .id(2L)
                .complaintId(100L)
                .userId(20L)
                .userName("Staff User")
                .userRole("STAFF")
                .updateType(UpdateType.PUBLIC_UPDATE)
                .message("Parts arrived")
                .isInternal(false)
                .createdAt(LocalDateTime.now())
                .build();

        when(complaintUpdateService.addStaffUpdate(eq(100L), any(ComplaintUpdateCreateRequest.class), isNull(), any(User.class)))
                .thenReturn(createdDto);

        ResponseEntity<ApiResponse<ComplaintUpdateDto>> response =
                staffController.createStaffUpdateJson(100L, request, staffDetails);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().isSuccess());
        assertEquals("Parts arrived", response.getBody().getData().getMessage());
    }

    @Test
    void createStaffUpdateMultipart_WithAttachments_ReturnsCreatedUpdateWithMetadata() {
        MockMultipartFile file1 = new MockMultipartFile("files", "photo.png", "image/png", "bytes".getBytes());
        UpdateAttachmentDto attachmentDto = new UpdateAttachmentDto(10L, 3L, "/uploads/photo.png", "photo.png", 5L, LocalDateTime.now());

        ComplaintUpdateDto createdDto = ComplaintUpdateDto.builder()
                .id(3L)
                .complaintId(100L)
                .userId(20L)
                .userName("Staff User")
                .userRole("STAFF")
                .updateType(UpdateType.INTERNAL_NOTE)
                .message("Internal note with attachment")
                .isInternal(true)
                .createdAt(LocalDateTime.now())
                .attachments(List.of(attachmentDto))
                .build();

        when(complaintUpdateService.addStaffUpdate(eq(100L), any(ComplaintUpdateCreateRequest.class), anyList(), any(User.class)))
                .thenReturn(createdDto);

        ResponseEntity<ApiResponse<ComplaintUpdateDto>> response =
                staffController.createStaffUpdateMultipart(
                        100L,
                        "Internal note with attachment",
                        "INTERNAL_NOTE",
                        true,
                        null,
                        List.of(file1),
                        null,
                        staffDetails
                );

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().isSuccess());
        assertEquals(1, response.getBody().getData().getAttachments().size());
        assertEquals("/uploads/photo.png", response.getBody().getData().getAttachments().get(0).getFileUrl());
    }

    @Test
    void createStaffUpdateMultipart_InvalidType_ThrowsBusinessRuleViolation() {
        assertThrows(BusinessRuleViolationException.class, () ->
                staffController.createStaffUpdateMultipart(
                        100L,
                        "Test message",
                        "INVALID_TYPE",
                        false,
                        null,
                        null,
                        null,
                        staffDetails
                )
        );
    }
}
