package com.campus.grievance.controller;

import com.campus.grievance.dto.*;
import com.campus.grievance.entity.Priority;
import com.campus.grievance.entity.User;
import com.campus.grievance.security.CustomUserDetails;
import com.campus.grievance.service.ComplaintService;
import com.campus.grievance.service.FeedbackService;
import com.campus.grievance.service.FileStorageService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/student")
@PreAuthorize("hasRole('STUDENT')")
public class StudentController {

    private final ComplaintService complaintService;
    private final FeedbackService feedbackService;
    private final FileStorageService fileStorageService;

    public StudentController(ComplaintService complaintService,
                             FeedbackService feedbackService,
                             FileStorageService fileStorageService) {
        this.complaintService = complaintService;
        this.feedbackService = feedbackService;
        this.fileStorageService = fileStorageService;
    }

    @PostMapping(value = "/complaints", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<ComplaintResponseDto>> createComplaint(
            @RequestParam("title") String title,
            @RequestParam("categoryId") Long categoryId,
            @RequestParam("description") String description,
            @RequestParam(value = "priority", required = false) Priority priority,
            @RequestParam(value = "facultyId", required = false) Long facultyId,
            @RequestPart(value = "photo", required = false) MultipartFile photo,
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        ComplaintCreateRequest request = new ComplaintCreateRequest();
        request.setTitle(title);
        request.setCategoryId(categoryId);
        request.setDescription(description);
        request.setPriority(priority != null ? priority : Priority.MEDIUM);
        request.setFacultyId(facultyId);

        String photoUrl = fileStorageService.storeFile(photo);
        User student = userDetails.getUser();

        ComplaintResponseDto response = complaintService.createComplaint(request, photoUrl, student);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Complaint created and auto-routed successfully", response));
    }

    @GetMapping("/complaints")
    public ResponseEntity<ApiResponse<List<ComplaintResponseDto>>> getMyComplaints(
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        User student = userDetails.getUser();
        return ResponseEntity.ok(ApiResponse.success("Complaints retrieved successfully", complaintService.getStudentComplaints(student)));
    }

    @PostMapping("/complaints/{id}/feedback")
    public ResponseEntity<ApiResponse<FeedbackDto>> submitFeedback(
            @PathVariable Long id,
            @Valid @RequestBody FeedbackRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        User student = userDetails.getUser();
        FeedbackDto response = feedbackService.submitFeedback(id, request, student);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Feedback submitted successfully", response));
    }

    @PostMapping("/complaints/{id}/confirm-resolution")
    public ResponseEntity<ApiResponse<ComplaintResponseDto>> confirmResolution(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        User student = userDetails.getUser();
        ComplaintResponseDto response = complaintService.confirmResolution(id, student);
        return ResponseEntity.ok(ApiResponse.success("Resolution confirmed successfully", response));
    }

    @PostMapping(value = "/complaints/{id}/reopen", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ApiResponse<ComplaintResponseDto>> reopenComplaintJson(
            @PathVariable Long id,
            @Valid @RequestBody ReopenRequestDto request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        User student = userDetails.getUser();
        ComplaintResponseDto response = complaintService.requestReopen(id, request, null, student);
        return ResponseEntity.ok(ApiResponse.success("Reopen request submitted successfully", response));
    }

    @PostMapping(value = "/complaints/{id}/reopen", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<ComplaintResponseDto>> reopenComplaintMultipart(
            @PathVariable Long id,
            @RequestParam("reason") String reason,
            @RequestPart(value = "attachments", required = false) List<MultipartFile> attachments,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        User student = userDetails.getUser();
        ReopenRequestDto request = new ReopenRequestDto(reason);
        ComplaintResponseDto response = complaintService.requestReopen(id, request, attachments, student);
        return ResponseEntity.ok(ApiResponse.success("Reopen request submitted successfully", response));
    }
}
