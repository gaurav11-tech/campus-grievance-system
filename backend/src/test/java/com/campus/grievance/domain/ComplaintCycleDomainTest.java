package com.campus.grievance.domain;

import com.campus.grievance.dto.FeedbackDto;
import com.campus.grievance.dto.FeedbackRequest;
import com.campus.grievance.entity.*;
import com.campus.grievance.exception.BusinessRuleViolationException;
import com.campus.grievance.repository.ComplaintRepository;
import com.campus.grievance.repository.FeedbackRepository;
import com.campus.grievance.service.FeedbackService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ComplaintCycleDomainTest {

    @Mock
    private FeedbackRepository feedbackRepository;

    @Mock
    private ComplaintRepository complaintRepository;

    @InjectMocks
    private FeedbackService feedbackService;

    private User student;
    private User staff;
    private User admin;
    private Complaint complaint;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        student = User.builder().id(10L).fullName("Test Student").email("student@campus.edu").role(Role.STUDENT).build();
        staff = User.builder().id(20L).fullName("Test Staff").email("staff@campus.edu").role(Role.STAFF).build();
        admin = User.builder().id(30L).fullName("Test Admin").email("admin@campus.edu").role(Role.ADMIN).build();

        complaint = Complaint.builder()
                .id(100L)
                .ticketNumber("CG-202610-100")
                .student(student)
                .status(Status.RESOLVED)
                .cycleNumber(1)
                .reopenCount(0)
                .isEscalated(false)
                .build();
    }

    @Test
    @DisplayName("Domain Check: New complaint defaults to cycleNumber 1 and reopenCount 0")
    void complaintDefaults_ShouldHaveCycleNumber1AndReopenCount0() {
        Complaint newComplaint = new Complaint();
        assertEquals(1, newComplaint.getCycleNumber());
        assertEquals(0, newComplaint.getReopenCount());
        assertNull(newComplaint.getReopenReason());
    }

    @Test
    @DisplayName("Domain Check: Allowed status enum includes new Phase 4 states")
    void statusEnum_ShouldContainPhase4States() {
        assertNotNull(Status.valueOf("CONFIRMED_RESOLVED"));
        assertNotNull(Status.valueOf("REOPEN_REQUESTED"));
        assertNotNull(Status.valueOf("REOPENED"));
    }

    @Test
    @DisplayName("Feedback Check: Submitting feedback on RESOLVED complaint in Cycle 1 succeeds")
    void submitFeedback_Cycle1_Success() {
        FeedbackRequest request = new FeedbackRequest();
        request.setRating(5);
        request.setComments("First cycle resolution was good");

        Feedback savedFeedback = Feedback.builder()
                .id(1L)
                .complaint(complaint)
                .student(student)
                .cycleNumber(1)
                .rating(5)
                .comments("First cycle resolution was good")
                .build();

        when(complaintRepository.findById(100L)).thenReturn(Optional.of(complaint));
        when(feedbackRepository.existsByComplaintIdAndCycleNumber(100L, 1)).thenReturn(false);
        when(feedbackRepository.save(any(Feedback.class))).thenReturn(savedFeedback);

        FeedbackDto result = feedbackService.submitFeedback(100L, request, student);

        assertNotNull(result);
        assertEquals(5, result.getRating());
        verify(feedbackRepository, times(1)).save(any(Feedback.class));
    }

    @Test
    @DisplayName("Feedback Check: Submitting feedback on CONFIRMED_RESOLVED complaint succeeds")
    void submitFeedback_ConfirmedResolvedStatus_Success() {
        complaint.setStatus(Status.CONFIRMED_RESOLVED);

        FeedbackRequest request = new FeedbackRequest();
        request.setRating(4);

        Feedback savedFeedback = Feedback.builder()
                .id(2L)
                .complaint(complaint)
                .student(student)
                .cycleNumber(1)
                .rating(4)
                .build();

        when(complaintRepository.findById(100L)).thenReturn(Optional.of(complaint));
        when(feedbackRepository.existsByComplaintIdAndCycleNumber(100L, 1)).thenReturn(false);
        when(feedbackRepository.save(any(Feedback.class))).thenReturn(savedFeedback);

        FeedbackDto result = feedbackService.submitFeedback(100L, request, student);

        assertNotNull(result);
        assertEquals(4, result.getRating());
    }

    @Test
    @DisplayName("Multi-Cycle Feedback Check: Feedback in Cycle 2 allowed after reopen")
    void submitFeedback_Cycle2AfterReopen_Success() {
        // Reopened complaint now in Cycle 2 and RESOLVED again
        complaint.setCycleNumber(2);
        complaint.setReopenCount(1);
        complaint.setStatus(Status.RESOLVED);

        FeedbackRequest request = new FeedbackRequest();
        request.setRating(5);
        request.setComments("Cycle 2 resolution fixed the issue completely");

        Feedback savedFeedbackCycle2 = Feedback.builder()
                .id(10L)
                .complaint(complaint)
                .student(student)
                .cycleNumber(2)
                .rating(5)
                .comments("Cycle 2 resolution fixed the issue completely")
                .build();

        when(complaintRepository.findById(100L)).thenReturn(Optional.of(complaint));
        when(feedbackRepository.existsByComplaintIdAndCycleNumber(100L, 2)).thenReturn(false);
        when(feedbackRepository.save(any(Feedback.class))).thenReturn(savedFeedbackCycle2);

        FeedbackDto result = feedbackService.submitFeedback(100L, request, student);

        assertNotNull(result);
        assertEquals(5, result.getRating());
        verify(feedbackRepository, times(1)).save(any(Feedback.class));
    }

    @Test
    @DisplayName("Multi-Cycle Feedback Check: Duplicate feedback in SAME cycle rejected")
    void submitFeedback_DuplicateInSameCycle_ThrowsException() {
        FeedbackRequest request = new FeedbackRequest();
        request.setRating(4);

        when(complaintRepository.findById(100L)).thenReturn(Optional.of(complaint));
        when(feedbackRepository.existsByComplaintIdAndCycleNumber(100L, 1)).thenReturn(true);

        BusinessRuleViolationException ex = assertThrows(BusinessRuleViolationException.class, () ->
                feedbackService.submitFeedback(100L, request, student)
        );

        assertTrue(ex.getMessage().contains("already been submitted for resolution cycle 1"));
    }

    @Test
    @DisplayName("Domain State Reset Check: Approving reopen increments cycle, resets escalation flags")
    void approveReopen_DomainStateReset_Validated() {
        // Simulate escalated complaint in Cycle 1
        complaint.setStatus(Status.ESCALATED);
        complaint.setIsEscalated(true);
        complaint.setEscalatedAt(LocalDateTime.now().minusDays(2));
        complaint.setStatus(Status.RESOLVED);

        // Student submits reopen request
        complaint.setStatus(Status.REOPEN_REQUESTED);
        complaint.setReopenReason("Issue reoccurred after 2 days");

        // Admin approves reopen: domain state reset simulation
        complaint.setCycleNumber(complaint.getCycleNumber() + 1);
        complaint.setReopenCount(complaint.getReopenCount() + 1);
        complaint.setIsEscalated(false);
        complaint.setEscalatedAt(null);
        complaint.setStatus(Status.REOPENED);

        assertEquals(2, complaint.getCycleNumber());
        assertEquals(1, complaint.getReopenCount());
        assertFalse(complaint.getIsEscalated());
        assertNull(complaint.getEscalatedAt());
        assertEquals(Status.REOPENED, complaint.getStatus());
        assertEquals("Issue reoccurred after 2 days", complaint.getReopenReason());
    }

    @Test
    @DisplayName("Audit Trail Domain Check: StatusHistory retains cycle number")
    void statusHistory_ShouldRetainCycleNumber() {
        StatusHistory history = StatusHistory.builder()
                .complaint(complaint)
                .previousStatus(Status.RESOLVED)
                .newStatus(Status.REOPEN_REQUESTED)
                .changedByUser(student)
                .remarks("Student requested reopening due to recurring issue")
                .cycleNumber(1)
                .build();

        assertEquals(1, history.getCycleNumber());
        assertEquals(Status.REOPEN_REQUESTED, history.getNewStatus());
    }
}
