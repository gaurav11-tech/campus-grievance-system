package com.campus.grievance.service;

import com.campus.grievance.dto.*;
import com.campus.grievance.entity.Complaint;
import com.campus.grievance.entity.Status;
import com.campus.grievance.repository.ComplaintRepository;
import com.campus.grievance.repository.FeedbackRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class AdminAnalyticsService {

    private final ComplaintRepository complaintRepository;
    private final FeedbackRepository feedbackRepository;

    public AdminAnalyticsService(ComplaintRepository complaintRepository, FeedbackRepository feedbackRepository) {
        this.complaintRepository = complaintRepository;
        this.feedbackRepository = feedbackRepository;
    }

    @Transactional(readOnly = true)
    public AdminAnalyticsSummaryResponse getAnalyticsSummary(LocalDateTime fromDate, LocalDateTime toDate) {
        List<Complaint> allComplaints = complaintRepository.findAll();

        // Apply optional date filtering if supplied
        if (fromDate != null) {
            allComplaints = allComplaints.stream()
                    .filter(c -> c.getCreatedAt() != null && !c.getCreatedAt().isBefore(fromDate))
                    .collect(Collectors.toList());
        }
        if (toDate != null) {
            allComplaints = allComplaints.stream()
                    .filter(c -> c.getCreatedAt() != null && !c.getCreatedAt().isAfter(toDate))
                    .collect(Collectors.toList());
        }

        long totalComplaints = allComplaints.size();
        long raised = allComplaints.stream().filter(c -> c.getStatus() == Status.RAISED).count();
        long assigned = allComplaints.stream().filter(c -> c.getStatus() == Status.ASSIGNED).count();
        long inProgress = allComplaints.stream().filter(c -> c.getStatus() == Status.IN_PROGRESS).count();
        long resolved = allComplaints.stream().filter(c -> c.getStatus() == Status.RESOLVED).count();
        long escalated = allComplaints.stream().filter(c -> Boolean.TRUE.equals(c.getIsEscalated()) || c.getStatus() == Status.ESCALATED).count();
        long reopened = allComplaints.stream().filter(c -> c.getStatus() == Status.REOPEN_REQUESTED || c.getStatus() == Status.REOPENED).count();
        long unassigned = allComplaints.stream().filter(c -> c.getFaculty() == null).count();

        double resolutionRate = totalComplaints > 0 ? (resolved * 100.0) / totalComplaints : 0.0;
        resolutionRate = Math.round(resolutionRate * 10.0) / 10.0;

        // Calculate Average Resolution Time in Hours (resolvedAt - createdAt) for resolved complaints
        List<Complaint> resolvedComplaints = allComplaints.stream()
                .filter(c -> c.getStatus() == Status.RESOLVED && c.getResolvedAt() != null && c.getCreatedAt() != null)
                .collect(Collectors.toList());

        double avgResolutionTimeHours = 0.0;
        if (!resolvedComplaints.isEmpty()) {
            long totalMinutes = 0;
            for (Complaint c : resolvedComplaints) {
                totalMinutes += ChronoUnit.MINUTES.between(c.getCreatedAt(), c.getResolvedAt());
            }
            avgResolutionTimeHours = (totalMinutes / 60.0) / resolvedComplaints.size();
            avgResolutionTimeHours = Math.round(avgResolutionTimeHours * 10.0) / 10.0;
        }

        Double rawAvgRating = feedbackRepository.getAverageRating();
        double avgRating = rawAvgRating != null ? Math.round(rawAvgRating * 10.0) / 10.0 : 0.0;

        // Group complaints by category
        Map<String, Long> categoryCountMap = allComplaints.stream()
                .filter(c -> c.getCategory() != null)
                .collect(Collectors.groupingBy(c -> c.getCategory().getName(), Collectors.counting()));

        List<CategoryComplaintCount> complaintsByCategory = categoryCountMap.entrySet().stream()
                .map(e -> new CategoryComplaintCount(e.getKey(), e.getValue()))
                .collect(Collectors.toList());

        // Group escalations by department
        Map<String, Long> escalationDeptMap = allComplaints.stream()
                .filter(c -> (Boolean.TRUE.equals(c.getIsEscalated()) || c.getStatus() == Status.ESCALATED) && c.getDepartment() != null)
                .collect(Collectors.groupingBy(c -> c.getDepartment().getName(), Collectors.counting()));

        List<DepartmentEscalationCount> escalationsByDepartment = escalationDeptMap.entrySet().stream()
                .map(e -> new DepartmentEscalationCount(e.getKey(), e.getValue()))
                .collect(Collectors.toList());

        // Group all complaints by department
        Map<String, Long> deptCountMap = allComplaints.stream()
                .filter(c -> c.getDepartment() != null)
                .collect(Collectors.groupingBy(c -> c.getDepartment().getName(), Collectors.counting()));

        List<DepartmentEscalationCount> complaintsByDepartment = deptCountMap.entrySet().stream()
                .map(e -> new DepartmentEscalationCount(e.getKey(), e.getValue()))
                .collect(Collectors.toList());

        // Aggregate faculty workload from filtered complaints
        Map<com.campus.grievance.entity.Faculty, List<Complaint>> facultyMap = allComplaints.stream()
                .filter(c -> c.getFaculty() != null)
                .collect(Collectors.groupingBy(Complaint::getFaculty));

        List<FacultyWorkloadDto> facultyWorkload = facultyMap.entrySet().stream()
                .map(e -> {
                    com.campus.grievance.entity.Faculty f = e.getKey();
                    List<Complaint> fComplaints = e.getValue();

                    long fTotalAssigned = fComplaints.size();
                    long fResolvedCount = fComplaints.stream()
                            .filter(c -> c.getStatus() == Status.RESOLVED || c.getStatus() == Status.CONFIRMED_RESOLVED)
                            .count();
                    long fPendingCount = fTotalAssigned - fResolvedCount;

                    String deptName = (f.getDepartment() != null && f.getDepartment().getName() != null)
                            ? f.getDepartment().getName()
                            : "General";

                    return FacultyWorkloadDto.builder()
                            .facultyId(f.getId())
                            .facultyCode(f.getFacultyId())
                            .facultyName(f.getFullName())
                            .departmentName(deptName)
                            .totalAssigned(fTotalAssigned)
                            .pendingCount(fPendingCount)
                            .resolvedCount(fResolvedCount)
                            .build();
                })
                .sorted((a, b) -> {
                    int cmp = Long.compare(b.getTotalAssigned(), a.getTotalAssigned());
                    if (cmp != 0) return cmp;
                    String nameA = a.getFacultyName() != null ? a.getFacultyName() : "";
                    String nameB = b.getFacultyName() != null ? b.getFacultyName() : "";
                    return nameA.compareToIgnoreCase(nameB);
                })
                .collect(Collectors.toList());

        return AdminAnalyticsSummaryResponse.builder()
                .totalComplaints(totalComplaints)
                .raisedCount(raised)
                .assignedCount(assigned)
                .inProgressCount(inProgress)
                .resolvedCount(resolved)
                .escalatedCount(escalated)
                .reopenedCount(reopened)
                .unassignedCount(unassigned)
                .resolutionRatePercentage(resolutionRate)
                .averageResolutionTimeHours(avgResolutionTimeHours)
                .averageFeedbackRating(avgRating)
                .complaintsByCategory(complaintsByCategory)
                .escalationsByDepartment(escalationsByDepartment)
                .complaintsByDepartment(complaintsByDepartment)
                .facultyWorkload(facultyWorkload)
                .build();
    }

    @Transactional(readOnly = true)
    public AdminDashboardDto getAdminDashboardStats() {
        AdminAnalyticsSummaryResponse summary = getAnalyticsSummary(null, null);

        Map<String, Long> catMap = new HashMap<>();
        summary.getComplaintsByCategory().forEach(c -> catMap.put(c.getCategory(), c.getCount()));

        Map<String, Long> deptMap = new HashMap<>();
        summary.getComplaintsByDepartment().forEach(d -> deptMap.put(d.getDepartment(), d.getCount()));

        Map<String, Long> escMap = new HashMap<>();
        summary.getEscalationsByDepartment().forEach(e -> escMap.put(e.getDepartment(), e.getCount()));

        return AdminDashboardDto.builder()
                .totalComplaints(summary.getTotalComplaints())
                .raisedCount(summary.getRaisedCount())
                .assignedCount(summary.getAssignedCount())
                .inProgressCount(summary.getInProgressCount())
                .resolvedCount(summary.getResolvedCount())
                .escalatedCount(summary.getEscalatedCount())
                .averageRating(summary.getAverageFeedbackRating())
                .categoryDistribution(catMap)
                .departmentDistribution(deptMap)
                .departmentEscalationCount(escMap)
                .build();
    }
}
