package com.campus.grievance.dto;

public class ComplaintFacultyAssignRequest {

    private Long facultyId;
    private String remarks;

    public ComplaintFacultyAssignRequest() {}

    public ComplaintFacultyAssignRequest(Long facultyId, String remarks) {
        this.facultyId = facultyId;
        this.remarks = remarks;
    }

    public Long getFacultyId() {
        return facultyId;
    }

    public void setFacultyId(Long facultyId) {
        this.facultyId = facultyId;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
}
