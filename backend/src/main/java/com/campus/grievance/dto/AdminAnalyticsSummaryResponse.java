package com.campus.grievance.dto;

import java.util.ArrayList;
import java.util.List;

public class AdminAnalyticsSummaryResponse {

    private Long totalComplaints = 0L;
    private Long raisedCount = 0L;
    private Long assignedCount = 0L;
    private Long inProgressCount = 0L;
    private Long resolvedCount = 0L;
    private Long escalatedCount = 0L;
    private Long reopenedCount = 0L;
    private Long unassignedCount = 0L;
    private Double resolutionRatePercentage = 0.0;
    private Double averageResolutionTimeHours = 0.0;
    private Double averageFeedbackRating = 0.0;
    private List<CategoryComplaintCount> complaintsByCategory = new ArrayList<>();
    private List<DepartmentEscalationCount> escalationsByDepartment = new ArrayList<>();
    private List<DepartmentEscalationCount> complaintsByDepartment = new ArrayList<>();
    private List<FacultyWorkloadDto> facultyWorkload = new ArrayList<>();

    public AdminAnalyticsSummaryResponse() {}

    public Long getTotalComplaints() { return totalComplaints; }
    public void setTotalComplaints(Long totalComplaints) { this.totalComplaints = totalComplaints; }

    public Long getRaisedCount() { return raisedCount; }
    public void setRaisedCount(Long raisedCount) { this.raisedCount = raisedCount; }

    public Long getAssignedCount() { return assignedCount; }
    public void setAssignedCount(Long assignedCount) { this.assignedCount = assignedCount; }

    public Long getInProgressCount() { return inProgressCount; }
    public void setInProgressCount(Long inProgressCount) { this.inProgressCount = inProgressCount; }

    public Long getResolvedCount() { return resolvedCount; }
    public void setResolvedCount(Long resolvedCount) { this.resolvedCount = resolvedCount; }

    public Long getEscalatedCount() { return escalatedCount; }
    public void setEscalatedCount(Long escalatedCount) { this.escalatedCount = escalatedCount; }

    public Long getReopenedCount() { return reopenedCount; }
    public void setReopenedCount(Long reopenedCount) { this.reopenedCount = reopenedCount; }

    public Long getUnassignedCount() { return unassignedCount; }
    public void setUnassignedCount(Long unassignedCount) { this.unassignedCount = unassignedCount; }

    public Double getResolutionRatePercentage() { return resolutionRatePercentage; }
    public void setResolutionRatePercentage(Double resolutionRatePercentage) { this.resolutionRatePercentage = resolutionRatePercentage; }

    public Double getAverageResolutionTimeHours() { return averageResolutionTimeHours; }
    public void setAverageResolutionTimeHours(Double averageResolutionTimeHours) { this.averageResolutionTimeHours = averageResolutionTimeHours; }

    public Double getAverageFeedbackRating() { return averageFeedbackRating; }
    public void setAverageFeedbackRating(Double averageFeedbackRating) { this.averageFeedbackRating = averageFeedbackRating; }

    public List<CategoryComplaintCount> getComplaintsByCategory() { return complaintsByCategory; }
    public void setComplaintsByCategory(List<CategoryComplaintCount> complaintsByCategory) { this.complaintsByCategory = complaintsByCategory; }

    public List<DepartmentEscalationCount> getEscalationsByDepartment() { return escalationsByDepartment; }
    public void setEscalationsByDepartment(List<DepartmentEscalationCount> escalationsByDepartment) { this.escalationsByDepartment = escalationsByDepartment; }

    public List<DepartmentEscalationCount> getComplaintsByDepartment() { return complaintsByDepartment; }
    public void setComplaintsByDepartment(List<DepartmentEscalationCount> complaintsByDepartment) { this.complaintsByDepartment = complaintsByDepartment; }

    public List<FacultyWorkloadDto> getFacultyWorkload() { return facultyWorkload; }
    public void setFacultyWorkload(List<FacultyWorkloadDto> facultyWorkload) { this.facultyWorkload = facultyWorkload; }

    public static AdminAnalyticsSummaryResponseBuilder builder() {
        return new AdminAnalyticsSummaryResponseBuilder();
    }

    public static class AdminAnalyticsSummaryResponseBuilder {
        private final AdminAnalyticsSummaryResponse instance = new AdminAnalyticsSummaryResponse();

        public AdminAnalyticsSummaryResponseBuilder totalComplaints(Long totalComplaints) { instance.setTotalComplaints(totalComplaints); return this; }
        public AdminAnalyticsSummaryResponseBuilder raisedCount(Long raisedCount) { instance.setRaisedCount(raisedCount); return this; }
        public AdminAnalyticsSummaryResponseBuilder assignedCount(Long assignedCount) { instance.setAssignedCount(assignedCount); return this; }
        public AdminAnalyticsSummaryResponseBuilder inProgressCount(Long inProgressCount) { instance.setInProgressCount(inProgressCount); return this; }
        public AdminAnalyticsSummaryResponseBuilder resolvedCount(Long resolvedCount) { instance.setResolvedCount(resolvedCount); return this; }
        public AdminAnalyticsSummaryResponseBuilder escalatedCount(Long escalatedCount) { instance.setEscalatedCount(escalatedCount); return this; }
        public AdminAnalyticsSummaryResponseBuilder reopenedCount(Long reopenedCount) { instance.setReopenedCount(reopenedCount); return this; }
        public AdminAnalyticsSummaryResponseBuilder unassignedCount(Long unassignedCount) { instance.setUnassignedCount(unassignedCount); return this; }
        public AdminAnalyticsSummaryResponseBuilder resolutionRatePercentage(Double resolutionRatePercentage) { instance.setResolutionRatePercentage(resolutionRatePercentage); return this; }
        public AdminAnalyticsSummaryResponseBuilder averageResolutionTimeHours(Double averageResolutionTimeHours) { instance.setAverageResolutionTimeHours(averageResolutionTimeHours); return this; }
        public AdminAnalyticsSummaryResponseBuilder averageFeedbackRating(Double averageFeedbackRating) { instance.setAverageFeedbackRating(averageFeedbackRating); return this; }
        public AdminAnalyticsSummaryResponseBuilder complaintsByCategory(List<CategoryComplaintCount> complaintsByCategory) { instance.setComplaintsByCategory(complaintsByCategory); return this; }
        public AdminAnalyticsSummaryResponseBuilder escalationsByDepartment(List<DepartmentEscalationCount> escalationsByDepartment) { instance.setEscalationsByDepartment(escalationsByDepartment); return this; }
        public AdminAnalyticsSummaryResponseBuilder complaintsByDepartment(List<DepartmentEscalationCount> complaintsByDepartment) { instance.setComplaintsByDepartment(complaintsByDepartment); return this; }
        public AdminAnalyticsSummaryResponseBuilder facultyWorkload(List<FacultyWorkloadDto> facultyWorkload) { instance.setFacultyWorkload(facultyWorkload); return this; }

        public AdminAnalyticsSummaryResponse build() { return instance; }
    }
}
