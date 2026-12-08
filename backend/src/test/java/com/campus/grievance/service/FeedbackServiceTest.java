package com.campus.grievance.service;

import com.campus.grievance.dto.FeedbackDto;
import com.campus.grievance.dto.FeedbackRequest;
import com.campus.grievance.entity.*;
import com.campus.grievance.exception.BusinessRuleViolationException;
import com.campus.grievance.exception.UnauthorizedException;
import com.campus.grievance.repository.ComplaintRepository;
import com.campus.grievance.repository.FeedbackRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class FeedbackServiceTest {

    @Mock
    private FeedbackRepository feedbackRepository;

    @Mock
    private ComplaintRepository complaintRepository;

    @InjectMocks
    private FeedbackService feedbackService;

    private User student;
    private User otherStudent;
    private Complaint resolvedComplaint;
    private Complaint inProgressComplaint;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        student = User.builder().id(10L).fullName("Alex Student").email("alex@campus.edu").role(Role.STUDENT).build();
        otherStudent = User.builder().id(20L).fullName("Bob Student").email("bob@campus.edu").role(Role.STUDENT).build();

        resolvedComplaint = Complaint.builder()
                .id(100L)
                .ticketNumber("CG-202609-100")
                .student(student)
                .status(Status.RESOLVED)
                .build();

        inProgressComplaint = Complaint.builder()
                .id(101L)
                .ticketNumber("CG-202609-101")
                .student(student)
                .status(Status.IN_PROGRESS)
                .build();
    }

    @Test
    void submitFeedback_ResolvedComplaint_Success() {
        FeedbackRequest request = new FeedbackRequest();
        request.setRating(5);
        request.setComments("Great resolution service!");

        Feedback savedFeedback = Feedback.builder()
                .id(1L)
                .complaint(resolvedComplaint)
                .student(student)
                .rating(5)
                .comments("Great resolution service!")
                .build();

        when(complaintRepository.findById(100L)).thenReturn(Optional.of(resolvedComplaint));
        when(feedbackRepository.existsByComplaintIdAndCycleNumber(eq(100L), anyInt())).thenReturn(false);
        when(feedbackRepository.save(any(Feedback.class))).thenReturn(savedFeedback);

        FeedbackDto result = feedbackService.submitFeedback(100L, request, student);

        assertNotNull(result);
        assertEquals(5, result.getRating());
        assertEquals("Great resolution service!", result.getComments());
        verify(feedbackRepository, times(1)).save(any(Feedback.class));
    }

    @Test
    void submitFeedback_UnresolvedComplaint_ThrowsBusinessRuleViolation() {
        FeedbackRequest request = new FeedbackRequest();
        request.setRating(4);

        when(complaintRepository.findById(101L)).thenReturn(Optional.of(inProgressComplaint));

        assertThrows(BusinessRuleViolationException.class, () -> feedbackService.submitFeedback(101L, request, student));
    }

    @Test
    void submitFeedback_DuplicateSubmission_ThrowsBusinessRuleViolation() {
        FeedbackRequest request = new FeedbackRequest();
        request.setRating(5);

        when(complaintRepository.findById(100L)).thenReturn(Optional.of(resolvedComplaint));
        when(feedbackRepository.existsByComplaintIdAndCycleNumber(eq(100L), anyInt())).thenReturn(true);

        assertThrows(BusinessRuleViolationException.class, () -> feedbackService.submitFeedback(100L, request, student));
    }

    @Test
    void submitFeedback_OtherStudentComplaint_ThrowsUnauthorized() {
        FeedbackRequest request = new FeedbackRequest();
        request.setRating(5);

        when(complaintRepository.findById(100L)).thenReturn(Optional.of(resolvedComplaint));

        // Bob tries to submit feedback for Alex's complaint
        assertThrows(UnauthorizedException.class, () -> feedbackService.submitFeedback(100L, request, otherStudent));
    }
}
