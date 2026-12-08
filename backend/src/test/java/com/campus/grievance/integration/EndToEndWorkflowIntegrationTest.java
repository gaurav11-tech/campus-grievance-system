package com.campus.grievance.integration;

import com.campus.grievance.dto.*;
import com.campus.grievance.entity.*;
import com.campus.grievance.repository.*;
import com.campus.grievance.scheduler.SLAEscalationScheduler;
import com.campus.grievance.service.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class EndToEndWorkflowIntegrationTest {

    @Mock
    private ComplaintRepository complaintRepository;

    @Mock
    private ComplaintCategoryRepository categoryRepository;

    @Mock
    private DepartmentRepository departmentRepository;

    @Mock
    private StatusHistoryRepository statusHistoryRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private FeedbackRepository feedbackRepository;

    @Mock
    private NotificationRepository notificationRepository;

    @Mock
    private NotificationService notificationService;

    @Mock
    private ComplaintRoutingService routingService;

    private ComplaintService complaintService;
    private FeedbackService feedbackService;
    private AdminAnalyticsService analyticsService;
    private SLAEscalationScheduler escalationScheduler;

    private User student;
    private User hostelStaff;
    private User adminUser;
    private Department hostelDepartment;
    private ComplaintCategory hostelCategory;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        complaintService = new ComplaintService(
                complaintRepository,
                categoryRepository,
                statusHistoryRepository,
                userRepository,
                feedbackRepository,
                notificationService,
                routingService
        );

        feedbackService = new FeedbackService(feedbackRepository, complaintRepository);
        analyticsService = new AdminAnalyticsService(complaintRepository, feedbackRepository);

        escalationScheduler = new SLAEscalationScheduler(
                complaintRepository,
                statusHistoryRepository,
                userRepository,
                notificationService
        );

        student = User.builder()
                .id(10L)
                .fullName("Test Student")
                .email("student@campus.edu")
                .role(Role.STUDENT)
                .studentId("STU-100")
                .build();

        hostelDepartment = Department.builder()
                .id(1L)
                .name("Hostel Department")
                .contactEmail("hostel@campus.edu")
                .build();

        hostelStaff = User.builder()
                .id(20L)
                .fullName("Hostel Officer")
                .email("staff.hostel@campus.edu")
                .role(Role.STAFF)
                .department(hostelDepartment)
                .build();

        adminUser = User.builder()
                .id(1L)
                .fullName("Admin Officer")
                .email("admin@campus.edu")
                .role(Role.ADMIN)
                .build();

        hostelCategory = ComplaintCategory.builder()
                .id(1L)
                .name("HOSTEL")
                .defaultSlaDays(5)
                .defaultDepartment(hostelDepartment)
                .build();

        when(userRepository.findByRole(Role.ADMIN)).thenReturn(Collections.singletonList(adminUser));
        when(userRepository.findByDepartmentId(1L)).thenReturn(Collections.singletonList(hostelStaff));
        when(routingService.determineTargetDepartment(hostelCategory)).thenReturn(hostelDepartment);
    }

    @Test
    @DisplayName("Complete E2E Realistic Scenario: Submit -> Auto Route -> Staff Process -> Resolve -> Feedback -> SLA Escalation")
    void executeCompleteRealisticScenario() {
        // Step 1: Student submits HOSTEL complaint
        ComplaintCreateRequest createRequest = new ComplaintCreateRequest();
        createRequest.setTitle("No Hot Water in Block A");
        createRequest.setCategoryId(1L);
        createRequest.setDescription("Hot water geyser is broken in Block A 2nd floor");
        createRequest.setPriority(Priority.HIGH);

        when(categoryRepository.findById(1L)).thenReturn(Optional.of(hostelCategory));

        when(complaintRepository.save(any(Complaint.class))).thenAnswer(invocation -> {
            Complaint c = invocation.getArgument(0);
            if (c.getId() == null) c.setId(500L);
            if (c.getCreatedAt() == null) c.setCreatedAt(LocalDateTime.now());
            return c;
        });

        ComplaintResponseDto createdResponse = complaintService.createComplaint(createRequest, null, student);

        assertNotNull(createdResponse);
        assertTrue(createdResponse.getTicketNumber().startsWith("CG-"));
        assertEquals("Hostel Department", createdResponse.getDepartmentName());
        assertEquals(Status.ASSIGNED, createdResponse.getStatus());

        // Verify Status History created: RAISED and ASSIGNED
        verify(statusHistoryRepository, times(2)).save(any(StatusHistory.class));
        verify(notificationService, times(1)).createNotification(eq(hostelStaff), anyString(), anyString(), eq(500L));

        // Step 2: Hostel Staff views department complaints and transitions ASSIGNED -> IN_PROGRESS
        Complaint savedComplaint = Complaint.builder()
                .id(500L)
                .ticketNumber(createdResponse.getTicketNumber())
                .student(student)
                .category(hostelCategory)
                .department(hostelDepartment)
                .title(createRequest.getTitle())
                .description(createRequest.getDescription())
                .priority(Priority.HIGH)
                .status(Status.ASSIGNED)
                .isEscalated(false)
                .createdAt(LocalDateTime.now())
                .build();

        when(complaintRepository.findById(500L)).thenReturn(Optional.of(savedComplaint));

        ComplaintStatusUpdateRequest inProgressRequest = new ComplaintStatusUpdateRequest();
        inProgressRequest.setStatus(Status.IN_PROGRESS);
        inProgressRequest.setResolutionRemarks("Technician dispatched to check geyser wiring");

        ComplaintResponseDto inProgressResponse = complaintService.updateComplaintStatus(500L, inProgressRequest, hostelStaff);
        assertEquals(Status.IN_PROGRESS, inProgressResponse.getStatus());

        // Step 3: Staff resolves complaint IN_PROGRESS -> RESOLVED with remarks
        ComplaintStatusUpdateRequest resolveRequest = new ComplaintStatusUpdateRequest();
        resolveRequest.setStatus(Status.RESOLVED);
        resolveRequest.setResolutionRemarks("Replaced burnt thermostat element. Hot water restored.");

        ComplaintResponseDto resolvedResponse = complaintService.updateComplaintStatus(500L, resolveRequest, hostelStaff);
        assertEquals(Status.RESOLVED, resolvedResponse.getStatus());
        assertNotNull(resolvedResponse.getResolvedAt());

        // Step 4: Student submits 5-star feedback
        FeedbackRequest feedbackRequest = new FeedbackRequest();
        feedbackRequest.setRating(5);
        feedbackRequest.setComments("Water heater fixed quickly! Thank you.");

        when(feedbackRepository.existsByComplaintId(500L)).thenReturn(false);
        Feedback savedFeedback = Feedback.builder()
                .id(100L)
                .complaint(savedComplaint)
                .student(student)
                .rating(5)
                .comments(feedbackRequest.getComments())
                .createdAt(LocalDateTime.now())
                .build();

        when(feedbackRepository.save(any(Feedback.class))).thenReturn(savedFeedback);

        FeedbackDto feedbackDto = feedbackService.submitFeedback(500L, feedbackRequest, student);
        assertEquals(5, feedbackDto.getRating());
        assertEquals("Water heater fixed quickly! Thank you.", feedbackDto.getComments());

        // Step 5: Test SLA Escalation on an overdue IN_PROGRESS complaint
        Complaint overdueComplaint = Complaint.builder()
                .id(600L)
                .ticketNumber("CG-202609-6000")
                .title("Mess Food Quality Issue")
                .category(hostelCategory)
                .department(hostelDepartment)
                .status(Status.IN_PROGRESS)
                .isEscalated(false)
                .createdAt(LocalDateTime.now().minusDays(10))
                .build();

        StatusHistory overdueHistory = StatusHistory.builder()
                .id(99L)
                .complaint(overdueComplaint)
                .newStatus(Status.IN_PROGRESS)
                .createdAt(LocalDateTime.now().minusDays(6)) // In Progress for 6 days (SLA is 5)
                .build();

        when(complaintRepository.findByStatus(Status.IN_PROGRESS)).thenReturn(Collections.singletonList(overdueComplaint));
        when(statusHistoryRepository.findFirstByComplaintIdAndNewStatusOrderByCreatedAtDesc(600L, Status.IN_PROGRESS))
                .thenReturn(Optional.of(overdueHistory));

        int escalatedCount = escalationScheduler.runSlaEscalationCheck();
        assertEquals(1, escalatedCount);
        assertTrue(overdueComplaint.getIsEscalated());
        assertEquals(Status.ESCALATED, overdueComplaint.getStatus());

        // Step 6: Verify Admin Analytics aggregation
        when(complaintRepository.findAll()).thenReturn(Arrays.asList(savedComplaint, overdueComplaint));
        when(feedbackRepository.getAverageRating()).thenReturn(5.0);

        AdminAnalyticsSummaryResponse analytics = analyticsService.getAnalyticsSummary(null, null);
        assertEquals(2L, analytics.getTotalComplaints());
        assertEquals(1L, analytics.getResolvedCount());
        assertEquals(1L, analytics.getEscalatedCount());
        assertEquals(5.0, analytics.getAverageFeedbackRating());
    }
}
