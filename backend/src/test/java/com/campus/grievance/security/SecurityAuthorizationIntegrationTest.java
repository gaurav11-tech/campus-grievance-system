package com.campus.grievance.security;

import com.campus.grievance.dto.ComplaintStatusUpdateRequest;
import com.campus.grievance.dto.FeedbackRequest;
import com.campus.grievance.entity.*;
import com.campus.grievance.exception.UnauthorizedException;
import com.campus.grievance.repository.*;
import com.campus.grievance.service.ComplaintService;
import com.campus.grievance.service.FeedbackService;
import com.campus.grievance.service.NotificationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SecurityAuthorizationIntegrationTest {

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
    private NotificationRepository notificationRepository;

    @Mock
    private NotificationService notificationServiceMock;

    private ComplaintService complaintService;
    private FeedbackService feedbackService;
    private NotificationService notificationService;

    private User studentA;
    private User studentB;
    private User hostelStaff;
    private User messStaff;
    private Department hostelDept;
    private Department messDept;
    private Complaint studentAComplaint;
    private Notification studentANotification;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        complaintService = new ComplaintService(
                complaintRepository,
                categoryRepository,
                statusHistoryRepository,
                userRepository,
                feedbackRepository,
                notificationServiceMock,
                null
        );

        feedbackService = new FeedbackService(feedbackRepository, complaintRepository);
        notificationService = new NotificationService(notificationRepository);

        hostelDept = Department.builder().id(1L).name("Hostel Department").build();
        messDept = Department.builder().id(2L).name("Mess Department").build();

        studentA = User.builder().id(10L).fullName("Student A").email("studenta@campus.edu").role(Role.STUDENT).build();
        studentB = User.builder().id(11L).fullName("Student B").email("studentb@campus.edu").role(Role.STUDENT).build();

        hostelStaff = User.builder().id(20L).fullName("Hostel Staff").role(Role.STAFF).department(hostelDept).build();
        messStaff = User.builder().id(21L).fullName("Mess Staff").role(Role.STAFF).department(messDept).build();

        studentAComplaint = Complaint.builder()
                .id(100L)
                .ticketNumber("CG-202609-0100")
                .student(studentA)
                .department(hostelDept)
                .status(Status.RESOLVED)
                .title("Hostel Fan Issue")
                .description("Fan making loud noise in room 101")
                .build();

        studentANotification = Notification.builder()
                .id(50L)
                .user(studentA)
                .title("Alert")
                .message("Test Notification")
                .isRead(false)
                .build();
    }

    @Test
    @DisplayName("IDOR Audit: Student B attempting to access Student A's complaint details throws UnauthorizedException")
    void getComplaintById_StudentBAccessingStudentA_ThrowsUnauthorizedException() {
        when(complaintRepository.findById(100L)).thenReturn(Optional.of(studentAComplaint));

        assertThrows(UnauthorizedException.class, () -> {
            complaintService.getComplaintById(100L, studentB);
        });
    }

    @Test
    @DisplayName("IDOR Audit: Student B attempting to access Student A's complaint history throws UnauthorizedException")
    void getComplaintHistory_StudentBAccessingStudentA_ThrowsUnauthorizedException() {
        when(complaintRepository.findById(100L)).thenReturn(Optional.of(studentAComplaint));

        assertThrows(UnauthorizedException.class, () -> {
            complaintService.getComplaintHistory(100L, studentB);
        });
    }

    @Test
    @DisplayName("IDOR Audit: Student B attempting to submit feedback on Student A's complaint throws UnauthorizedException")
    void submitFeedback_StudentBOnStudentAComplaint_ThrowsUnauthorizedException() {
        when(complaintRepository.findById(100L)).thenReturn(Optional.of(studentAComplaint));

        FeedbackRequest request = new FeedbackRequest();
        request.setRating(5);
        request.setComments("Trying to hijack feedback");

        assertThrows(UnauthorizedException.class, () -> {
            feedbackService.submitFeedback(100L, request, studentB);
        });
    }

    @Test
    @DisplayName("Department Isolation Audit: Mess Staff attempting to process Hostel complaint throws UnauthorizedException")
    void updateComplaintStatus_MessStaffOnHostelComplaint_ThrowsUnauthorizedException() {
        when(complaintRepository.findById(100L)).thenReturn(Optional.of(studentAComplaint));

        ComplaintStatusUpdateRequest request = new ComplaintStatusUpdateRequest();
        request.setStatus(Status.IN_PROGRESS);

        assertThrows(UnauthorizedException.class, () -> {
            complaintService.updateComplaintStatus(100L, request, messStaff);
        });
    }

    @Test
    @DisplayName("Notification Isolation Audit: User B attempting to mark User A's notification as read is safely ignored")
    void markAsRead_UserBMarkingUserANotification_NotModified() {
        when(notificationRepository.findById(50L)).thenReturn(Optional.of(studentANotification));

        notificationService.markAsRead(50L, studentB.getId());

        assertFalse(studentANotification.getIsRead());
        verify(notificationRepository, never()).save(any(Notification.class));
    }
}
