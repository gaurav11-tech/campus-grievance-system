package com.campus.grievance.workflow;

import com.campus.grievance.dto.*;
import com.campus.grievance.entity.*;
import com.campus.grievance.exception.BusinessRuleViolationException;
import com.campus.grievance.exception.UnauthorizedException;
import com.campus.grievance.repository.*;
import com.campus.grievance.scheduler.SLAEscalationScheduler;
import com.campus.grievance.service.ComplaintRoutingService;
import com.campus.grievance.service.ComplaintService;
import com.campus.grievance.service.ComplaintUpdateService;
import com.campus.grievance.service.NotificationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class ComplaintWorkflowPhase4CTest {

    @Mock
    private ComplaintRepository complaintRepository;

    @Mock
    private ComplaintCategoryRepository categoryRepository;

    @Mock
    private StatusHistoryRepository statusHistoryRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private FeedbackRepository feedbackRepository;

    @Mock
    private NotificationService notificationService;

    @Mock
    private ComplaintRoutingService routingService;

    @Mock
    private FacultyRepository facultyRepository;

    @Mock
    private ComplaintUpdateService complaintUpdateService;

    @InjectMocks
    private ComplaintService complaintService;

    private SLAEscalationScheduler slaEscalationScheduler;

    private User student;
    private User otherStudent;
    private User staff;
    private User admin;
    private Department department;
    private ComplaintCategory category;
    private Complaint complaint;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        slaEscalationScheduler = new SLAEscalationScheduler(
                complaintRepository,
                statusHistoryRepository,
                userRepository,
                notificationService
        );

        department = Department.builder().id(1L).name("Hostel Department").build();
        category = ComplaintCategory.builder().id(1L).name("HOSTEL").defaultSlaDays(3).build();

        student = User.builder().id(10L).fullName("Alice Student").email("alice@campus.edu").role(Role.STUDENT).build();
        otherStudent = User.builder().id(99L).fullName("Bob Student").email("bob@campus.edu").role(Role.STUDENT).build();
        staff = User.builder().id(20L).fullName("Hostel Staff").email("staff@campus.edu").role(Role.STAFF).department(department).build();
        admin = User.builder().id(30L).fullName("System Admin").email("admin@campus.edu").role(Role.ADMIN).build();

        complaint = Complaint.builder()
                .id(100L)
                .ticketNumber("CG-202610-100")
                .student(student)
                .category(category)
                .department(department)
                .title("Water leakage in Hostel Block A")
                .description("Tap broken and leaking continuously")
                .status(Status.RESOLVED)
                .cycleNumber(1)
                .reopenCount(0)
                .isEscalated(false)
                .build();
    }

    @Test
    @DisplayName("1. Student resolution confirmation succeeds for owner when status is RESOLVED")
    void confirmResolution_Success() {
        when(complaintRepository.findById(100L)).thenReturn(Optional.of(complaint));
        when(complaintRepository.save(any(Complaint.class))).thenAnswer(inv -> inv.getArgument(0));
        when(userRepository.findByDepartmentId(1L)).thenReturn(List.of(staff));

        ComplaintResponseDto response = complaintService.confirmResolution(100L, student);

        assertNotNull(response);
        assertEquals(Status.CONFIRMED_RESOLVED, response.getStatus());
        assertEquals(1, response.getCycleNumber());
        verify(statusHistoryRepository, times(1)).save(any(StatusHistory.class));
        verify(notificationService, times(1)).createNotification(eq(staff), anyString(), anyString(), eq(100L));
    }

    @Test
    @DisplayName("2. Non-owner student cannot confirm resolution")
    void confirmResolution_Unauthorized() {
        when(complaintRepository.findById(100L)).thenReturn(Optional.of(complaint));

        assertThrows(UnauthorizedException.class, () -> complaintService.confirmResolution(100L, otherStudent));
    }

    @Test
    @DisplayName("3. Confirmation fails if complaint status is not RESOLVED")
    void confirmResolution_InvalidStatus() {
        complaint.setStatus(Status.IN_PROGRESS);
        when(complaintRepository.findById(100L)).thenReturn(Optional.of(complaint));

        BusinessRuleViolationException ex = assertThrows(BusinessRuleViolationException.class, () ->
                complaintService.confirmResolution(100L, student)
        );
        assertTrue(ex.getMessage().contains("RESOLVED status"));
    }

    @Test
    @DisplayName("4a. Student submits valid reopen request from RESOLVED status")
    void requestReopen_FromResolved_Success() {
        ReopenRequestDto request = new ReopenRequestDto("Leakage started again after repair");
        when(complaintRepository.findById(100L)).thenReturn(Optional.of(complaint));
        when(complaintRepository.save(any(Complaint.class))).thenAnswer(inv -> inv.getArgument(0));
        when(userRepository.findByRole(Role.ADMIN)).thenReturn(List.of(admin));

        ComplaintResponseDto response = complaintService.requestReopen(100L, request, null, student);

        assertNotNull(response);
        assertEquals(Status.REOPEN_REQUESTED, response.getStatus());
        assertEquals("Leakage started again after repair", response.getReopenReason());
        assertEquals(1, response.getCycleNumber());

        ArgumentCaptor<StatusHistory> historyCaptor = ArgumentCaptor.forClass(StatusHistory.class);
        verify(statusHistoryRepository, times(1)).save(historyCaptor.capture());
        StatusHistory savedHistory = historyCaptor.getValue();
        assertEquals(Status.RESOLVED, savedHistory.getPreviousStatus());
        assertEquals(Status.REOPEN_REQUESTED, savedHistory.getNewStatus());
        assertEquals(student.getId(), savedHistory.getChangedByUser().getId());

        verify(notificationService, times(1)).createNotification(eq(admin), anyString(), anyString(), eq(100L));
    }

    @Test
    @DisplayName("4b. Student submits valid reopen request from CONFIRMED_RESOLVED status")
    void requestReopen_FromConfirmedResolved_Success() {
        complaint.setStatus(Status.CONFIRMED_RESOLVED);
        ReopenRequestDto request = new ReopenRequestDto("Issue returned after initial confirmation");
        when(complaintRepository.findById(100L)).thenReturn(Optional.of(complaint));
        when(complaintRepository.save(any(Complaint.class))).thenAnswer(inv -> inv.getArgument(0));
        when(userRepository.findByRole(Role.ADMIN)).thenReturn(List.of(admin));

        ComplaintResponseDto response = complaintService.requestReopen(100L, request, null, student);

        assertNotNull(response);
        assertEquals(Status.REOPEN_REQUESTED, response.getStatus());
        assertEquals("Issue returned after initial confirmation", response.getReopenReason());
        assertEquals(1, response.getCycleNumber());

        ArgumentCaptor<StatusHistory> historyCaptor = ArgumentCaptor.forClass(StatusHistory.class);
        verify(statusHistoryRepository, times(1)).save(historyCaptor.capture());
        StatusHistory savedHistory = historyCaptor.getValue();
        assertEquals(Status.CONFIRMED_RESOLVED, savedHistory.getPreviousStatus());
        assertEquals(Status.REOPEN_REQUESTED, savedHistory.getNewStatus());

        verify(notificationService, times(1)).createNotification(eq(admin), anyString(), anyString(), eq(100L));
    }

    @Test
    @DisplayName("4c. Reopen request rejected when complaint is in invalid non-resolved status")
    void requestReopen_InvalidStatus_ThrowsException() {
        ReopenRequestDto request = new ReopenRequestDto("Reopen attempt");
        for (Status invalidStatus : List.of(Status.RAISED, Status.ASSIGNED, Status.IN_PROGRESS, Status.REOPENED, Status.ESCALATED)) {
            complaint.setStatus(invalidStatus);
            when(complaintRepository.findById(100L)).thenReturn(Optional.of(complaint));

            BusinessRuleViolationException ex = assertThrows(
                    BusinessRuleViolationException.class,
                    () -> complaintService.requestReopen(100L, request, null, student)
            );
            assertTrue(ex.getMessage().contains("RESOLVED or CONFIRMED_RESOLVED status"));
        }
    }

    @Test
    @DisplayName("5. Reopen request fails if reason is missing or blank")
    void requestReopen_MissingReason() {
        ReopenRequestDto request = new ReopenRequestDto("   ");
        when(complaintRepository.findById(100L)).thenReturn(Optional.of(complaint));

        assertThrows(BusinessRuleViolationException.class, () -> complaintService.requestReopen(100L, request, null, student));
    }

    @Test
    @DisplayName("6. Reopen request rejected if already pending REOPEN_REQUESTED")
    void requestReopen_DuplicatePending() {
        complaint.setStatus(Status.REOPEN_REQUESTED);
        ReopenRequestDto request = new ReopenRequestDto("Second request");
        when(complaintRepository.findById(100L)).thenReturn(Optional.of(complaint));

        BusinessRuleViolationException ex = assertThrows(BusinessRuleViolationException.class, () ->
                complaintService.requestReopen(100L, request, null, student)
        );
        assertTrue(ex.getMessage().contains("already pending review"));
    }

    @Test
    @DisplayName("7. Admin approves reopen request: cycleNumber & reopenCount increment, status becomes REOPENED")
    void reviewReopen_Approve_Success() {
        complaint.setStatus(Status.REOPEN_REQUESTED);
        complaint.setReopenReason("Plumbing issue persists");

        ReopenReviewRequestDto reviewRequest = new ReopenReviewRequestDto(ReopenReviewAction.APPROVE, "Approved for re-inspection");
        when(complaintRepository.findById(100L)).thenReturn(Optional.of(complaint));
        when(complaintRepository.save(any(Complaint.class))).thenAnswer(inv -> inv.getArgument(0));
        when(userRepository.findByDepartmentId(1L)).thenReturn(List.of(staff));

        ComplaintResponseDto response = complaintService.reviewReopenRequest(100L, reviewRequest, admin);

        assertNotNull(response);
        assertEquals(Status.REOPENED, response.getStatus());
        assertEquals(2, response.getCycleNumber());
        assertEquals(1, response.getReopenCount());
        assertFalse(response.getIsEscalated());
        assertNull(response.getEscalatedAt());
        verify(statusHistoryRepository, times(1)).save(any(StatusHistory.class));
        verify(notificationService, times(2)).createNotification(any(User.class), anyString(), anyString(), eq(100L));
    }

    @Test
    @DisplayName("8. Admin rejects reopen request: status becomes CONFIRMED_RESOLVED, cycleNumber remains 1")
    void reviewReopen_Reject_Success() {
        complaint.setStatus(Status.REOPEN_REQUESTED);
        complaint.setReopenReason("Unjustified reopen request");

        ReopenReviewRequestDto reviewRequest = new ReopenReviewRequestDto(ReopenReviewAction.REJECT, "Issue was already verified by warden");
        when(complaintRepository.findById(100L)).thenReturn(Optional.of(complaint));
        when(complaintRepository.save(any(Complaint.class))).thenAnswer(inv -> inv.getArgument(0));

        ComplaintResponseDto response = complaintService.reviewReopenRequest(100L, reviewRequest, admin);

        assertNotNull(response);
        assertEquals(Status.CONFIRMED_RESOLVED, response.getStatus());
        assertEquals(1, response.getCycleNumber());
        assertEquals(0, response.getReopenCount());
        verify(statusHistoryRepository, times(1)).save(any(StatusHistory.class));
        verify(notificationService, times(1)).createNotification(eq(student), anyString(), anyString(), eq(100L));
    }

    @Test
    @DisplayName("9. Non-admin user cannot review reopen requests")
    void reviewReopen_NonAdmin_Forbidden() {
        complaint.setStatus(Status.REOPEN_REQUESTED);
        ReopenReviewRequestDto reviewRequest = new ReopenReviewRequestDto(ReopenReviewAction.APPROVE, "Looks okay");

        assertThrows(UnauthorizedException.class, () -> complaintService.reviewReopenRequest(100L, reviewRequest, staff));
    }

    @Test
    @DisplayName("10. Duplicate/repeated admin review attempts fail when status is no longer REOPEN_REQUESTED")
    void reviewReopen_DuplicateReview_Fails() {
        complaint.setStatus(Status.REOPENED); // Already reviewed & approved
        ReopenReviewRequestDto reviewRequest = new ReopenReviewRequestDto(ReopenReviewAction.APPROVE, "Second approve");
        when(complaintRepository.findById(100L)).thenReturn(Optional.of(complaint));

        BusinessRuleViolationException ex = assertThrows(BusinessRuleViolationException.class, () ->
                complaintService.reviewReopenRequest(100L, reviewRequest, admin)
        );
        assertTrue(ex.getMessage().contains("not pending a reopen request review"));
    }

    @Test
    @DisplayName("11. SLA Escalation Scheduler uses cycle-aware start timestamp for reopened complaint")
    void slaScheduler_UsesCycleAwareTimestamp() {
        Complaint reopenedComplaint = Complaint.builder()
                .id(200L)
                .ticketNumber("CG-202610-200")
                .student(student)
                .category(category) // SLA = 3 days
                .department(department)
                .status(Status.REOPENED)
                .cycleNumber(2)
                .reopenCount(1)
                .isEscalated(false)
                .build();

        // Old IN_PROGRESS entry from Cycle 1 (10 days ago)
        StatusHistory cycle1History = StatusHistory.builder()
                .complaint(reopenedComplaint)
                .previousStatus(Status.ASSIGNED)
                .newStatus(Status.IN_PROGRESS)
                .cycleNumber(1)
                .createdAt(LocalDateTime.now().minusDays(10))
                .build();

        // New REOPENED entry for Cycle 2 (1 day ago - within SLA)
        StatusHistory cycle2History = StatusHistory.builder()
                .complaint(reopenedComplaint)
                .previousStatus(Status.REOPEN_REQUESTED)
                .newStatus(Status.REOPENED)
                .cycleNumber(2)
                .createdAt(LocalDateTime.now().minusDays(1))
                .build();

        when(complaintRepository.findAll()).thenReturn(List.of(reopenedComplaint));
        when(userRepository.findByRole(Role.ADMIN)).thenReturn(List.of(admin));

        when(statusHistoryRepository.findFirstByComplaintIdAndNewStatusAndCycleNumberOrderByCreatedAtDesc(200L, Status.IN_PROGRESS, 2))
                .thenReturn(Optional.empty());
        when(statusHistoryRepository.findFirstByComplaintIdAndNewStatusAndCycleNumberOrderByCreatedAtDesc(200L, Status.REOPENED, 2))
                .thenReturn(Optional.of(cycle2History));

        int escalatedCount = slaEscalationScheduler.runSlaEscalationCheck();

        // 1 day elapsed < 3 days SLA threshold -> should NOT be escalated
        assertEquals(0, escalatedCount);
        assertFalse(reopenedComplaint.getIsEscalated());
    }
}
