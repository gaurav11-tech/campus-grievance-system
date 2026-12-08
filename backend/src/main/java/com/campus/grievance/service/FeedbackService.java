package com.campus.grievance.service;

import com.campus.grievance.dto.FeedbackDto;
import com.campus.grievance.dto.FeedbackRequest;
import com.campus.grievance.entity.Complaint;
import com.campus.grievance.entity.Feedback;
import com.campus.grievance.entity.Status;
import com.campus.grievance.entity.User;
import com.campus.grievance.exception.BusinessRuleViolationException;
import com.campus.grievance.exception.ResourceNotFoundException;
import com.campus.grievance.exception.UnauthorizedException;
import com.campus.grievance.repository.ComplaintRepository;
import com.campus.grievance.repository.FeedbackRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FeedbackService {

    private final FeedbackRepository feedbackRepository;
    private final ComplaintRepository complaintRepository;

    public FeedbackService(FeedbackRepository feedbackRepository, ComplaintRepository complaintRepository) {
        this.feedbackRepository = feedbackRepository;
        this.complaintRepository = complaintRepository;
    }

    @Transactional
    public FeedbackDto submitFeedback(Long complaintId, FeedbackRequest request, User student) {
        Complaint complaint = complaintRepository.findById(complaintId)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint", "id", complaintId));

        if (!complaint.getStudent().getId().equals(student.getId())) {
            throw new UnauthorizedException("You can only submit feedback for your own complaints");
        }

        if (complaint.getStatus() != Status.RESOLVED && complaint.getStatus() != Status.CONFIRMED_RESOLVED) {
            throw new BusinessRuleViolationException("Feedback can only be submitted after complaint is RESOLVED or CONFIRMED_RESOLVED");
        }

        if (feedbackRepository.existsByComplaintIdAndCycleNumber(complaintId, complaint.getCycleNumber())) {
            throw new BusinessRuleViolationException("Feedback has already been submitted for resolution cycle " + complaint.getCycleNumber());
        }

        Feedback feedback = Feedback.builder()
                .complaint(complaint)
                .student(student)
                .cycleNumber(complaint.getCycleNumber())
                .rating(request.getRating())
                .comments(request.getComments())
                .build();

        Feedback savedFeedback = feedbackRepository.save(feedback);

        return mapToDto(savedFeedback);
    }

    @Transactional(readOnly = true)
    public FeedbackDto getFeedbackByComplaintId(Long complaintId) {
        Feedback feedback = feedbackRepository.findFirstByComplaintIdOrderByCycleNumberDesc(complaintId)
                .orElseThrow(() -> new ResourceNotFoundException("Feedback for complaint ID " + complaintId + " not found"));
        return mapToDto(feedback);
    }

    private FeedbackDto mapToDto(Feedback feedback) {
        return FeedbackDto.builder()
                .id(feedback.getId())
                .complaintId(feedback.getComplaint().getId())
                .ticketNumber(feedback.getComplaint().getTicketNumber())
                .studentId(feedback.getStudent().getId())
                .studentName(feedback.getStudent().getFullName())
                .rating(feedback.getRating())
                .comments(feedback.getComments())
                .createdAt(feedback.getCreatedAt())
                .build();
    }
}
