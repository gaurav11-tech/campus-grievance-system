package com.campus.grievance.controller;

import com.campus.grievance.dto.ApiResponse;
import com.campus.grievance.dto.ComplaintResponseDto;
import com.campus.grievance.dto.ComplaintStatusUpdateRequest;
import com.campus.grievance.dto.ComplaintUpdateCreateRequest;
import com.campus.grievance.dto.ComplaintUpdateDto;
import com.campus.grievance.entity.UpdateType;
import com.campus.grievance.entity.User;
import com.campus.grievance.exception.BusinessRuleViolationException;
import com.campus.grievance.security.CustomUserDetails;
import com.campus.grievance.service.ComplaintService;
import com.campus.grievance.service.ComplaintUpdateService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/staff")
@PreAuthorize("hasAnyRole('STAFF', 'ADMIN')")
public class StaffController {

    private final ComplaintService complaintService;
    private final ComplaintUpdateService complaintUpdateService;

    public StaffController(ComplaintService complaintService,
                           ComplaintUpdateService complaintUpdateService) {
        this.complaintService = complaintService;
        this.complaintUpdateService = complaintUpdateService;
    }

    @GetMapping("/complaints")
    public ResponseEntity<ApiResponse<List<ComplaintResponseDto>>> getDepartmentComplaints(
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        User staff = userDetails.getUser();
        List<ComplaintResponseDto> complaints = complaintService.getStaffDepartmentComplaints(staff);
        return ResponseEntity.ok(ApiResponse.success("Department complaints retrieved successfully", complaints));
    }

    @PutMapping("/complaints/{id}/status")
    public ResponseEntity<ApiResponse<ComplaintResponseDto>> updateComplaintStatus(
            @PathVariable Long id,
            @Valid @RequestBody ComplaintStatusUpdateRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        User staff = userDetails.getUser();
        ComplaintResponseDto response = complaintService.updateComplaintStatus(id, request, staff);
        return ResponseEntity.ok(ApiResponse.success("Complaint status updated successfully", response));
    }

    @PostMapping(value = "/complaints/{id}/updates", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<ComplaintUpdateDto>> createStaffUpdateMultipart(
            @PathVariable Long id,
            @RequestParam(value = "message", required = false) String message,
            @RequestParam(value = "updateType", required = false) String updateTypeStr,
            @RequestParam(value = "isInternal", required = false) Boolean isInternal,
            @RequestPart(value = "update", required = false) ComplaintUpdateCreateRequest updatePart,
            @RequestPart(value = "files", required = false) List<MultipartFile> files,
            @RequestPart(value = "attachments", required = false) List<MultipartFile> attachments,
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        User staff = userDetails.getUser();

        String finalMessage = message;
        UpdateType finalUpdateType = null;
        Boolean finalIsInternal = isInternal;

        if (updatePart != null) {
            if (finalMessage == null || finalMessage.trim().isEmpty()) {
                finalMessage = updatePart.getMessage();
            }
            if (finalUpdateType == null) {
                finalUpdateType = updatePart.getUpdateType();
            }
            if (finalIsInternal == null) {
                finalIsInternal = updatePart.getIsInternal();
            }
        }

        if (updateTypeStr != null && !updateTypeStr.trim().isEmpty()) {
            try {
                finalUpdateType = UpdateType.valueOf(updateTypeStr.trim().toUpperCase());
            } catch (IllegalArgumentException e) {
                throw new BusinessRuleViolationException("Invalid update type: " + updateTypeStr);
            }
        }

        if (finalUpdateType == null) {
            finalUpdateType = (finalIsInternal != null && finalIsInternal) ? UpdateType.INTERNAL_NOTE : UpdateType.PUBLIC_UPDATE;
        }

        ComplaintUpdateCreateRequest request = new ComplaintUpdateCreateRequest(
                finalUpdateType,
                finalMessage,
                finalIsInternal != null ? finalIsInternal : (finalUpdateType == UpdateType.INTERNAL_NOTE)
        );

        List<MultipartFile> combinedFiles = new ArrayList<>();
        if (files != null) combinedFiles.addAll(files);
        if (attachments != null) combinedFiles.addAll(attachments);

        ComplaintUpdateDto response = complaintUpdateService.addStaffUpdate(id, request, combinedFiles, staff);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Complaint update added successfully", response));
    }

    @PostMapping(value = "/complaints/{id}/updates", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ApiResponse<ComplaintUpdateDto>> createStaffUpdateJson(
            @PathVariable Long id,
            @Valid @RequestBody ComplaintUpdateCreateRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        User staff = userDetails.getUser();
        ComplaintUpdateDto response = complaintUpdateService.addStaffUpdate(id, request, null, staff);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Complaint update added successfully", response));
    }
}
