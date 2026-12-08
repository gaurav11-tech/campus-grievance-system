package com.campus.grievance.dto;

import java.util.Map;

public class AdminDashboardDto {
    private long totalComplaints;
    private long raisedCount;
    private long assignedCount;
    private long inProgressCount;
    private long resolvedCount;
    private long escalatedCount;
    private double averageRating;

    private Map<String, Long> categoryDistribution;
    private Map<String, Long> departmentDistribution;
    private Map<String, Long> departmentEscalationCount;

    public AdminDashboardDto() {}

    public AdminDashboardDto(long totalComplaints, long raisedCount, long assignedCount, long inProgressCount,
                             long resolvedCount, long escalatedCount, double averageRating,
                             Map<String, Long> categoryDistribution, Map<String, Long> departmentDistribution,
                             Map<String, Long> departmentEscalationCount) {
        this.totalComplaints = totalComplaints;
        this.raisedCount = raisedCount;
        this.assignedCount = assignedCount;
        this.inProgressCount = inProgressCount;
        this.resolvedCount = resolvedCount;
        this.escalatedCount = escalatedCount;
        this.averageRating = averageRating;
        this.categoryDistribution = categoryDistribution;
        this.departmentDistribution = departmentDistribution;
        this.departmentEscalationCount = departmentEscalationCount;
    }

    public long getTotalComplaints() { return totalComplaints; }
    public void setTotalComplaints(long totalComplaints) { this.totalComplaints = totalComplaints; }

    public long getRaisedCount() { return raisedCount; }
    public void setRaisedCount(long raisedCount) { this.raisedCount = raisedCount; }

    public long getAssignedCount() { return assignedCount; }
    public void setAssignedCount(long assignedCount) { this.assignedCount = assignedCount; }

    public long getInProgressCount() { return inProgressCount; }
    public void setInProgressCount(long inProgressCount) { this.inProgressCount = inProgressCount; }

    public long getResolvedCount() { return resolvedCount; }
    public void setResolvedCount(long resolvedCount) { this.resolvedCount = resolvedCount; }

    public long getEscalatedCount() { return escalatedCount; }
    public void setEscalatedCount(long escalatedCount) { this.escalatedCount = escalatedCount; }

    public double getAverageRating() { return averageRating; }
    public void setAverageRating(double averageRating) { this.averageRating = averageRating; }

    public Map<String, Long> getCategoryDistribution() { return categoryDistribution; }
    public void setCategoryDistribution(Map<String, Long> categoryDistribution) { this.categoryDistribution = categoryDistribution; }

    public Map<String, Long> getDepartmentDistribution() { return departmentDistribution; }
    public void setDepartmentDistribution(Map<String, Long> departmentDistribution) { this.departmentDistribution = departmentDistribution; }

    public Map<String, Long> getDepartmentEscalationCount() { return departmentEscalationCount; }
    public void setDepartmentEscalationCount(Map<String, Long> departmentEscalationCount) { this.departmentEscalationCount = departmentEscalationCount; }

    public static AdminDashboardDtoBuilder builder() {
        return new AdminDashboardDtoBuilder();
    }

    public static class AdminDashboardDtoBuilder {
        private long totalComplaints;
        private long raisedCount;
        private long assignedCount;
        private long inProgressCount;
        private long resolvedCount;
        private long escalatedCount;
        private double averageRating;
        private Map<String, Long> categoryDistribution;
        private Map<String, Long> departmentDistribution;
        private Map<String, Long> departmentEscalationCount;

        public AdminDashboardDtoBuilder totalComplaints(long totalComplaints) { this.totalComplaints = totalComplaints; return this; }
        public AdminDashboardDtoBuilder raisedCount(long raisedCount) { this.raisedCount = raisedCount; return this; }
        public AdminDashboardDtoBuilder assignedCount(long assignedCount) { this.assignedCount = assignedCount; return this; }
        public AdminDashboardDtoBuilder inProgressCount(long inProgressCount) { this.inProgressCount = inProgressCount; return this; }
        public AdminDashboardDtoBuilder resolvedCount(long resolvedCount) { this.resolvedCount = resolvedCount; return this; }
        public AdminDashboardDtoBuilder escalatedCount(long escalatedCount) { this.escalatedCount = escalatedCount; return this; }
        public AdminDashboardDtoBuilder averageRating(double averageRating) { this.averageRating = averageRating; return this; }
        public AdminDashboardDtoBuilder categoryDistribution(Map<String, Long> categoryDistribution) { this.categoryDistribution = categoryDistribution; return this; }
        public AdminDashboardDtoBuilder departmentDistribution(Map<String, Long> departmentDistribution) { this.departmentDistribution = departmentDistribution; return this; }
        public AdminDashboardDtoBuilder departmentEscalationCount(Map<String, Long> departmentEscalationCount) { this.departmentEscalationCount = departmentEscalationCount; return this; }

        public AdminDashboardDto build() {
            return new AdminDashboardDto(totalComplaints, raisedCount, assignedCount, inProgressCount, resolvedCount,
                    escalatedCount, averageRating, categoryDistribution, departmentDistribution, departmentEscalationCount);
        }
    }
}
