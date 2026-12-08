package com.campus.grievance.controller;

import com.campus.grievance.dto.AdminAnalyticsSummaryResponse;
import com.campus.grievance.dto.ApiResponse;
import com.campus.grievance.service.AdminAnalyticsService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/admin/analytics")
@PreAuthorize("hasRole('ADMIN')")
public class AdminAnalyticsController {

    private final AdminAnalyticsService analyticsService;

    public AdminAnalyticsController(AdminAnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @GetMapping("/summary")
    public ResponseEntity<ApiResponse<AdminAnalyticsSummaryResponse>> getAnalyticsSummary(
            @RequestParam(value = "fromDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fromDate,
            @RequestParam(value = "toDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime toDate) {

        AdminAnalyticsSummaryResponse analytics = analyticsService.getAnalyticsSummary(fromDate, toDate);
        return ResponseEntity.ok(ApiResponse.success("Admin analytics summary retrieved successfully", analytics));
    }
}
