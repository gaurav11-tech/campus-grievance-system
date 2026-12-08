package com.campus.grievance.controller;

import com.campus.grievance.dto.ApiResponse;
import com.campus.grievance.dto.FacultyCreateRequest;
import com.campus.grievance.dto.FacultyDto;
import com.campus.grievance.dto.FacultyUpdateRequest;
import com.campus.grievance.service.FacultyService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class FacultyController {

    private final FacultyService facultyService;

    public FacultyController(FacultyService facultyService) {
        this.facultyService = facultyService;
    }

    // Student & Authenticated User Endpoint: Get active staff list for complaint form dropdown
    @GetMapping("/api/faculty/active")
    public ResponseEntity<ApiResponse<List<FacultyDto>>> getActiveFaculty(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Long departmentId) {
        List<FacultyDto> list = facultyService.getActiveFaculty(category, departmentId);
        return ResponseEntity.ok(ApiResponse.success("Active staff list retrieved successfully", list));
    }

    // Admin Endpoints
    @GetMapping("/api/admin/faculty/next-id")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<java.util.Map<String, String>>> getNextFacultyId(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Long departmentId) {
        String nextId = facultyService.generateNextFacultyId(category, departmentId);
        return ResponseEntity.ok(ApiResponse.success("Next staff ID preview generated", java.util.Map.of("facultyId", nextId)));
    }

    @GetMapping("/api/admin/faculty")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<FacultyDto>>> getAllFaculty(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) Boolean isActive,
            @RequestParam(required = false) String search) {
        List<FacultyDto> list = facultyService.getAllFaculty(category, departmentId, isActive, search);
        return ResponseEntity.ok(ApiResponse.success("All directory staff records retrieved successfully", list));
    }

    @GetMapping("/api/admin/faculty/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<FacultyDto>> getFacultyById(@PathVariable Long id) {
        FacultyDto faculty = facultyService.getFacultyById(id);
        return ResponseEntity.ok(ApiResponse.success("Staff details retrieved successfully", faculty));
    }

    @PostMapping("/api/admin/faculty")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<FacultyDto>> createFaculty(@Valid @RequestBody FacultyCreateRequest request) {
        FacultyDto created = facultyService.createFaculty(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Staff record created successfully", created));
    }

    @PutMapping("/api/admin/faculty/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<FacultyDto>> updateFaculty(
            @PathVariable Long id,
            @Valid @RequestBody FacultyUpdateRequest request) {
        FacultyDto updated = facultyService.updateFaculty(id, request);
        return ResponseEntity.ok(ApiResponse.success("Staff record updated successfully", updated));
    }

    @PatchMapping("/api/admin/faculty/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<FacultyDto>> toggleFacultyStatus(
            @PathVariable Long id,
            @RequestParam Boolean isActive) {
        FacultyDto updated = facultyService.toggleFacultyStatus(id, isActive);
        return ResponseEntity.ok(ApiResponse.success("Staff status updated successfully", updated));
    }
}
