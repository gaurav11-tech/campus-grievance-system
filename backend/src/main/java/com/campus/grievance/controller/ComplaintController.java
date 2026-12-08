package com.campus.grievance.controller;

import com.campus.grievance.dto.ApiResponse;
import com.campus.grievance.dto.ComplaintFacultyAssignRequest;
import com.campus.grievance.dto.ComplaintResponseDto;
import com.campus.grievance.dto.ComplaintUpdateDto;
import com.campus.grievance.dto.StatusHistoryDto;
import com.campus.grievance.entity.User;
import com.campus.grievance.security.CustomUserDetails;
import com.campus.grievance.service.ComplaintService;
import com.campus.grievance.service.ComplaintUpdateService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/complaints")
public class ComplaintController {

    private final ComplaintService complaintService;
    private final ComplaintUpdateService complaintUpdateService;

    public ComplaintController(ComplaintService complaintService,
                               ComplaintUpdateService complaintUpdateService) {
        this.complaintService = complaintService;
        this.complaintUpdateService = complaintUpdateService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ComplaintResponseDto>> getComplaintById(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        User currentUser = userDetails.getUser();
        ComplaintResponseDto complaint = complaintService.getComplaintById(id, currentUser);
        return ResponseEntity.ok(ApiResponse.success("Complaint details retrieved successfully", complaint));
    }

    @PatchMapping("/{id}/assign-faculty")
    @PreAuthorize("hasAnyRole('STAFF', 'ADMIN')")
    public ResponseEntity<ApiResponse<ComplaintResponseDto>> assignFaculty(
            @PathVariable Long id,
            @RequestBody(required = false) ComplaintFacultyAssignRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        User currentUser = userDetails.getUser();
        ComplaintResponseDto updated = complaintService.assignFacultyToComplaint(id, request, currentUser);
        return ResponseEntity.ok(ApiResponse.success("Faculty assignment updated successfully", updated));
    }

    @GetMapping("/{id}/history")
    public ResponseEntity<ApiResponse<List<StatusHistoryDto>>> getComplaintHistory(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        User currentUser = userDetails.getUser();
        List<StatusHistoryDto> history = complaintService.getComplaintHistory(id, currentUser);
        return ResponseEntity.ok(ApiResponse.success("Complaint status history timeline retrieved successfully", history));
    }

    @GetMapping("/{id}/updates")
    public ResponseEntity<ApiResponse<List<ComplaintUpdateDto>>> getComplaintUpdates(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        User currentUser = userDetails.getUser();
        List<ComplaintUpdateDto> updates = complaintUpdateService.getComplaintUpdates(id, currentUser);
        return ResponseEntity.ok(ApiResponse.success("Complaint timeline updates retrieved successfully", updates));
    }
}
