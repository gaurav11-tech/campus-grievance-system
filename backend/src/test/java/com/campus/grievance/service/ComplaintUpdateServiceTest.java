package com.campus.grievance.service;

import com.campus.grievance.dto.ComplaintUpdateCreateRequest;
import com.campus.grievance.dto.ComplaintUpdateDto;
import com.campus.grievance.entity.*;
import com.campus.grievance.exception.BusinessRuleViolationException;
import com.campus.grievance.exception.ResourceNotFoundException;
import com.campus.grievance.exception.UnauthorizedException;
import com.campus.grievance.repository.ComplaintRepository;
import com.campus.grievance.repository.ComplaintUpdateRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

class ComplaintUpdateServiceTest {

    @Mock
    private ComplaintUpdateRepository updateRepository;

    @Mock
    private ComplaintRepository complaintRepository;

    @Mock
    private FileStorageService fileStorageService;

    @InjectMocks
    private ComplaintUpdateService updateService;

    private User student;
    private User otherStudent;
    private User staff;
    private User otherStaff;
    private User admin;
    private Department hostelDept;
    private Department academicDept;
    private Complaint complaint;
    private Faculty facultyMember;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        hostelDept = new Department(1L, "Hostel Department", "Hostel management", "hostel@campus.edu", LocalDateTime.now());
        academicDept = new Department(2L, "Academic Department", "Academic affairs", "academic@campus.edu", LocalDateTime.now());

        student = new User(10L, "Student One", "student1@campus.edu", "pass", Role.STUDENT, "STU-001", null, LocalDateTime.now());
        otherStudent = new User(11L, "Student Two", "student2@campus.edu", "pass", Role.STUDENT, "STU-002", null, LocalDateTime.now());

        staff = new User(20L, "Staff One", "staff1@campus.edu", "pass", Role.STAFF, null, hostelDept, LocalDateTime.now());
        otherStaff = new User(21L, "Staff Two", "staff2@campus.edu", "pass", Role.STAFF, null, academicDept, LocalDateTime.now());

        admin = new User(30L, "System Admin", "admin@campus.edu", "pass", Role.ADMIN, null, null, LocalDateTime.now());

        facultyMember = new Faculty(100L, "FAC-01", "Dr. Faculty", "staff1@campus.edu", hostelDept, "Warden", true, LocalDateTime.now(), LocalDateTime.now());

        complaint = Complaint.builder()
                .id(1001L)
                .ticketNumber("CG-202610-1001")
                .student(student)
                .department(hostelDept)
                .title("Hostel Room Water Leakage")
                .description("Continuous tap leakage in Room 102")
                .status(Status.IN_PROGRESS)
                .priority(Priority.HIGH)
                .build();
    }

    @Test
    void getComplaintUpdates_AsStudentOwner_ShouldReturnPublicUpdatesOnly() {
        ComplaintUpdate publicUpdate = ComplaintUpdate.builder()
                .id(1L)
                .complaint(complaint)
                .user(staff)
                .updateType(UpdateType.PUBLIC_UPDATE)
                .message("Technician dispatched to inspect tap")
                .isInternal(false)
                .build();

        when(complaintRepository.findById(1001L)).thenReturn(Optional.of(complaint));
        when(updateRepository.findByComplaintIdAndIsInternalFalseOrderByCreatedAtAsc(1001L))
                .thenReturn(List.of(publicUpdate));

        List<ComplaintUpdateDto> result = updateService.getComplaintUpdates(1001L, student);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Technician dispatched to inspect tap", result.get(0).getMessage());
        assertFalse(result.get(0).getIsInternal());
        verify(updateRepository, times(1)).findByComplaintIdAndIsInternalFalseOrderByCreatedAtAsc(1001L);
        verify(updateRepository, never()).findByComplaintIdOrderByCreatedAtAsc(any());
    }

    @Test
    void getComplaintUpdates_AsOtherStudent_ShouldThrowUnauthorizedException() {
        when(complaintRepository.findById(1001L)).thenReturn(Optional.of(complaint));

        UnauthorizedException exception = assertThrows(UnauthorizedException.class, () ->
                updateService.getComplaintUpdates(1001L, otherStudent)
        );

        assertTrue(exception.getMessage().contains("not authorized to access updates"));
    }

    @Test
    void getComplaintUpdates_AsStaffInAssignedDepartment_ShouldReturnAllUpdatesIncludingInternal() {
        ComplaintUpdate publicUpdate = ComplaintUpdate.builder()
                .id(1L).complaint(complaint).user(staff).updateType(UpdateType.PUBLIC_UPDATE)
                .message("Public note").isInternal(false).build();

        ComplaintUpdate internalNote = ComplaintUpdate.builder()
                .id(2L).complaint(complaint).user(staff).updateType(UpdateType.INTERNAL_NOTE)
                .message("Internal note for staff only").isInternal(true).build();

        when(complaintRepository.findById(1001L)).thenReturn(Optional.of(complaint));
        when(updateRepository.findByComplaintIdOrderByCreatedAtAsc(1001L))
                .thenReturn(List.of(publicUpdate, internalNote));

        List<ComplaintUpdateDto> result = updateService.getComplaintUpdates(1001L, staff);

        assertEquals(2, result.size());
        verify(updateRepository, times(1)).findByComplaintIdOrderByCreatedAtAsc(1001L);
    }

    @Test
    void getComplaintUpdates_AsStaffInDifferentDepartment_ShouldThrowUnauthorizedException() {
        when(complaintRepository.findById(1001L)).thenReturn(Optional.of(complaint));

        UnauthorizedException exception = assertThrows(UnauthorizedException.class, () ->
                updateService.getComplaintUpdates(1001L, otherStaff)
        );

        assertTrue(exception.getMessage().contains("belonging to their assigned department"));
    }

    @Test
    void getComplaintUpdates_AsStaffFilingAgainstSelf_ShouldThrowUnauthorizedException() {
        complaint.setFaculty(facultyMember); // facultyMember has email staff1@campus.edu matching staff user

        when(complaintRepository.findById(1001L)).thenReturn(Optional.of(complaint));

        UnauthorizedException exception = assertThrows(UnauthorizedException.class, () ->
                updateService.getComplaintUpdates(1001L, staff)
        );

        assertTrue(exception.getMessage().contains("filed against themselves"));
    }

    @Test
    void getComplaintUpdates_AsAdmin_ShouldReturnAllUpdates() {
        when(complaintRepository.findById(1001L)).thenReturn(Optional.of(complaint));
        when(updateRepository.findByComplaintIdOrderByCreatedAtAsc(1001L)).thenReturn(Collections.emptyList());

        List<ComplaintUpdateDto> result = updateService.getComplaintUpdates(1001L, admin);

        assertNotNull(result);
        verify(updateRepository, times(1)).findByComplaintIdOrderByCreatedAtAsc(1001L);
    }

    @Test
    void addComplaintUpdate_StudentCreatingInternalNote_ShouldThrowBusinessRuleViolationException() {
        ComplaintUpdateCreateRequest request = new ComplaintUpdateCreateRequest(UpdateType.INTERNAL_NOTE, "Secret note", true);

        when(complaintRepository.findById(1001L)).thenReturn(Optional.of(complaint));

        BusinessRuleViolationException exception = assertThrows(BusinessRuleViolationException.class, () ->
                updateService.addComplaintUpdate(1001L, request, null, student)
        );

        assertTrue(exception.getMessage().contains("Students cannot create internal notes"));
    }

    @Test
    void addComplaintUpdate_EmptyMessage_ShouldThrowBusinessRuleViolationException() {
        ComplaintUpdateCreateRequest request = new ComplaintUpdateCreateRequest(UpdateType.PUBLIC_UPDATE, "   ", false);

        when(complaintRepository.findById(1001L)).thenReturn(Optional.of(complaint));

        BusinessRuleViolationException exception = assertThrows(BusinessRuleViolationException.class, () ->
                updateService.addComplaintUpdate(1001L, request, null, student)
        );

        assertTrue(exception.getMessage().contains("message is required and cannot be empty"));
    }

    @Test
    void addComplaintUpdate_ValidPublicUpdate_ShouldSaveAndReturnDto() {
        ComplaintUpdateCreateRequest request = new ComplaintUpdateCreateRequest(UpdateType.PUBLIC_UPDATE, "Plumber scheduled for tomorrow morning", false);

        ComplaintUpdate savedUpdate = ComplaintUpdate.builder()
                .id(50L)
                .complaint(complaint)
                .user(staff)
                .updateType(UpdateType.PUBLIC_UPDATE)
                .message("Plumber scheduled for tomorrow morning")
                .isInternal(false)
                .createdAt(LocalDateTime.now())
                .attachments(new ArrayList<>())
                .build();

        when(complaintRepository.findById(1001L)).thenReturn(Optional.of(complaint));
        when(updateRepository.save(any(ComplaintUpdate.class))).thenReturn(savedUpdate);

        ComplaintUpdateDto result = updateService.addComplaintUpdate(1001L, request, null, staff);

        assertNotNull(result);
        assertEquals(50L, result.getId());
        assertEquals("Plumber scheduled for tomorrow morning", result.getMessage());
        assertEquals(UpdateType.PUBLIC_UPDATE, result.getUpdateType());
        assertFalse(result.getIsInternal());
        verify(updateRepository, times(1)).save(any(ComplaintUpdate.class));
    }

    @Test
    void getComplaintUpdates_ComplaintNotFound_ShouldThrowResourceNotFoundException() {
        when(complaintRepository.findById(9999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () ->
                updateService.getComplaintUpdates(9999L, student)
        );
    }

    @Test
    void addStaffUpdate_AsStudent_ShouldThrowUnauthorizedException() {
        ComplaintUpdateCreateRequest request = new ComplaintUpdateCreateRequest(UpdateType.PUBLIC_UPDATE, "Student attempting staff update", false);

        UnauthorizedException exception = assertThrows(UnauthorizedException.class, () ->
                updateService.addStaffUpdate(1001L, request, null, student)
        );

        assertTrue(exception.getMessage().contains("Students cannot create staff updates"));
    }

    @Test
    void addStaffUpdate_AsAuthorizedStaff_ShouldSaveInternalNote() {
        ComplaintUpdateCreateRequest request = new ComplaintUpdateCreateRequest(UpdateType.INTERNAL_NOTE, "Internal audit log: ordered spare parts", true);

        ComplaintUpdate savedUpdate = ComplaintUpdate.builder()
                .id(60L)
                .complaint(complaint)
                .user(staff)
                .updateType(UpdateType.INTERNAL_NOTE)
                .message("Internal audit log: ordered spare parts")
                .isInternal(true)
                .createdAt(LocalDateTime.now())
                .attachments(new ArrayList<>())
                .build();

        when(complaintRepository.findById(1001L)).thenReturn(Optional.of(complaint));
        when(updateRepository.save(any(ComplaintUpdate.class))).thenReturn(savedUpdate);

        ComplaintUpdateDto result = updateService.addStaffUpdate(1001L, request, null, staff);

        assertNotNull(result);
        assertEquals(60L, result.getId());
        assertTrue(result.getIsInternal());
        assertEquals(UpdateType.INTERNAL_NOTE, result.getUpdateType());
    }

    @Test
    void addComplaintUpdate_WithMultipleAttachments_ShouldSaveAllAttachments() {
        ComplaintUpdateCreateRequest request = new ComplaintUpdateCreateRequest(UpdateType.PUBLIC_UPDATE, "Inspection photo attached", false);

        MockMultipartFile file1 = new MockMultipartFile("files", "photo1.png", "image/png", "image content 1".getBytes());
        MockMultipartFile file2 = new MockMultipartFile("files", "doc1.pdf", "application/pdf", "pdf content 2".getBytes());

        when(complaintRepository.findById(1001L)).thenReturn(Optional.of(complaint));
        when(fileStorageService.storeFile(file1)).thenReturn("/uploads/uuid1.png");
        when(fileStorageService.storeFile(file2)).thenReturn("/uploads/uuid2.pdf");

        ComplaintUpdate savedUpdate = ComplaintUpdate.builder()
                .id(70L)
                .complaint(complaint)
                .user(staff)
                .updateType(UpdateType.PUBLIC_UPDATE)
                .message("Inspection photo attached")
                .isInternal(false)
                .createdAt(LocalDateTime.now())
                .attachments(new ArrayList<>())
                .build();

        when(updateRepository.save(any(ComplaintUpdate.class))).thenAnswer(invocation -> {
            ComplaintUpdate u = invocation.getArgument(0);
            u.setId(70L);
            return u;
        });

        ComplaintUpdateDto result = updateService.addComplaintUpdate(1001L, request, List.of(file1, file2), staff);

        assertNotNull(result);
        assertEquals(2, result.getAttachments().size());
        assertEquals("/uploads/uuid1.png", result.getAttachments().get(0).getFileUrl());
        assertEquals("/uploads/uuid2.pdf", result.getAttachments().get(1).getFileUrl());
        verify(fileStorageService, times(1)).storeFile(file1);
        verify(fileStorageService, times(1)).storeFile(file2);
    }

    @Test
    void addComplaintUpdate_WhenAttachmentFails_ShouldCleanupSavedFilesAndRethrow() {
        ComplaintUpdateCreateRequest request = new ComplaintUpdateCreateRequest(UpdateType.PUBLIC_UPDATE, "Attachment failure test", false);

        MockMultipartFile file1 = new MockMultipartFile("files", "photo1.png", "image/png", "image content 1".getBytes());
        MockMultipartFile file2 = new MockMultipartFile("files", "script.exe", "application/octet-stream", "bad binary".getBytes());

        when(complaintRepository.findById(1001L)).thenReturn(Optional.of(complaint));
        when(fileStorageService.storeFile(file1)).thenReturn("/uploads/uuid1.png");
        when(fileStorageService.storeFile(file2)).thenThrow(new BusinessRuleViolationException("Only image and document files are allowed"));

        BusinessRuleViolationException exception = assertThrows(BusinessRuleViolationException.class, () ->
                updateService.addComplaintUpdate(1001L, request, List.of(file1, file2), staff)
        );

        assertTrue(exception.getMessage().contains("Only image and document files are allowed"));
        verify(fileStorageService, times(1)).deleteFile("/uploads/uuid1.png");
        verify(updateRepository, never()).save(any());
    }
}
