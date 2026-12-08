package com.campus.grievance.dto;

public class FacultyWorkloadDto {

    private Long facultyId;
    private String facultyCode;
    private String facultyName;
    private String departmentName;
    private Long totalAssigned = 0L;
    private Long pendingCount = 0L;
    private Long resolvedCount = 0L;

    public FacultyWorkloadDto() {}

    public FacultyWorkloadDto(Long facultyId, String facultyCode, String facultyName, String departmentName,
                              Long totalAssigned, Long pendingCount, Long resolvedCount) {
        this.facultyId = facultyId;
        this.facultyCode = facultyCode;
        this.facultyName = facultyName;
        this.departmentName = departmentName;
        this.totalAssigned = totalAssigned != null ? totalAssigned : 0L;
        this.pendingCount = pendingCount != null ? pendingCount : 0L;
        this.resolvedCount = resolvedCount != null ? resolvedCount : 0L;
    }

    public Long getFacultyId() { return facultyId; }
    public void setFacultyId(Long facultyId) { this.facultyId = facultyId; }

    public String getFacultyCode() { return facultyCode; }
    public void setFacultyCode(String facultyCode) { this.facultyCode = facultyCode; }

    public String getFacultyName() { return facultyName; }
    public void setFacultyName(String facultyName) { this.facultyName = facultyName; }

    public String getDepartmentName() { return departmentName; }
    public void setDepartmentName(String departmentName) { this.departmentName = departmentName; }

    public Long getTotalAssigned() { return totalAssigned; }
    public void setTotalAssigned(Long totalAssigned) { this.totalAssigned = totalAssigned; }

    public Long getPendingCount() { return pendingCount; }
    public void setPendingCount(Long pendingCount) { this.pendingCount = pendingCount; }

    public Long getResolvedCount() { return resolvedCount; }
    public void setResolvedCount(Long resolvedCount) { this.resolvedCount = resolvedCount; }

    public static FacultyWorkloadDtoBuilder builder() {
        return new FacultyWorkloadDtoBuilder();
    }

    public static class FacultyWorkloadDtoBuilder {
        private final FacultyWorkloadDto instance = new FacultyWorkloadDto();

        public FacultyWorkloadDtoBuilder facultyId(Long facultyId) { instance.setFacultyId(facultyId); return this; }
        public FacultyWorkloadDtoBuilder facultyCode(String facultyCode) { instance.setFacultyCode(facultyCode); return this; }
        public FacultyWorkloadDtoBuilder facultyName(String facultyName) { instance.setFacultyName(facultyName); return this; }
        public FacultyWorkloadDtoBuilder departmentName(String departmentName) { instance.setDepartmentName(departmentName); return this; }
        public FacultyWorkloadDtoBuilder totalAssigned(Long totalAssigned) { instance.setTotalAssigned(totalAssigned); return this; }
        public FacultyWorkloadDtoBuilder pendingCount(Long pendingCount) { instance.setPendingCount(pendingCount); return this; }
        public FacultyWorkloadDtoBuilder resolvedCount(Long resolvedCount) { instance.setResolvedCount(resolvedCount); return this; }

        public FacultyWorkloadDto build() { return instance; }
    }
}
