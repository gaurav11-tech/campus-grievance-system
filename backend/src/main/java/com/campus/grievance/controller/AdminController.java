package com.campus.grievance.controller;

import com.campus.grievance.dto.*;
import com.campus.grievance.repository.UserRepository;
import com.campus.grievance.scheduler.SLAEscalationScheduler;
import com.campus.grievance.service.AdminAnalyticsService;
import com.campus.grievance.service.AuthService;
import com.campus.grievance.service.ComplaintService;
import com.campus.grievance.entity.User;
import com.campus.grievance.security.CustomUserDetails;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminAnalyticsService analyticsService;
    private final ComplaintService complaintService;
    private final UserRepository userRepository;
    private final AuthService authService;
    private final SLAEscalationScheduler escalationScheduler;

    public AdminController(AdminAnalyticsService analyticsService,
                           ComplaintService complaintService,
                           UserRepository userRepository,
                           AuthService authService,
                           SLAEscalationScheduler escalationScheduler) {
        this.analyticsService = analyticsService;
        this.complaintService = complaintService;
        this.userRepository = userRepository;
        this.authService = authService;
        this.escalationScheduler = escalationScheduler;
    }

    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<AdminDashboardDto>> getDashboardStats() {
        AdminDashboardDto stats = analyticsService.getAdminDashboardStats();
        return ResponseEntity.ok(ApiResponse.success("Admin dashboard statistics retrieved successfully", stats));
    }

    @GetMapping("/complaints")
    public ResponseEntity<ApiResponse<List<ComplaintResponseDto>>> getAllComplaints() {
        return ResponseEntity.ok(ApiResponse.success("All complaints retrieved successfully", complaintService.getAllComplaintsForAdmin()));
    }

    @GetMapping("/escalated")
    public ResponseEntity<ApiResponse<List<ComplaintResponseDto>>> getEscalatedComplaints() {
        return ResponseEntity.ok(ApiResponse.success("Escalated complaints retrieved successfully", complaintService.getEscalatedComplaints()));
    }

    @PostMapping("/escalate-now")
    public ResponseEntity<ApiResponse<String>> triggerSlaEscalationJob() {
        escalationScheduler.runSlaEscalationCheck();
        return ResponseEntity.ok(ApiResponse.success("SLA Escalation background job executed successfully"));
    }

    @PostMapping("/complaints/{id}/review-reopen")
    public ResponseEntity<ApiResponse<ComplaintResponseDto>> reviewReopenRequest(
            @PathVariable Long id,
            @Valid @RequestBody ReopenReviewRequestDto request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        User admin = userDetails.getUser();
        ComplaintResponseDto response = complaintService.reviewReopenRequest(id, request, admin);
        return ResponseEntity.ok(ApiResponse.success("Reopen request review submitted successfully", response));
    }

    @GetMapping("/users")
    public ResponseEntity<ApiResponse<List<UserDto>>> getAllUsers() {
        List<UserDto> users = userRepository.findAll()
                .stream()
                .map(authService::mapToUserDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success("Users list retrieved successfully", users));
    }

    @PutMapping("/users/{id}")
    public ResponseEntity<ApiResponse<UserDto>> updateStudentProfile(
            @PathVariable Long id,
            @Valid @RequestBody StudentProfileUpdateRequest request) {
        UserDto updated = authService.updateStudentProfile(id, request);
        return ResponseEntity.ok(ApiResponse.success("Student profile updated successfully", updated));
    }

    @PatchMapping("/users/{id}/status")
    public ResponseEntity<ApiResponse<UserDto>> toggleStudentStatus(
            @PathVariable Long id,
            @Valid @RequestBody UserStatusUpdateRequest request) {
        UserDto updated = authService.toggleStudentStatus(id, request.getIsActive());
        String statusLabel = Boolean.TRUE.equals(request.getIsActive()) ? "activated" : "deactivated";
        return ResponseEntity.ok(ApiResponse.success("Student account " + statusLabel + " successfully", updated));
    }
}
