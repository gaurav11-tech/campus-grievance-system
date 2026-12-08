package com.campus.grievance.dto;

import java.time.LocalDateTime;

public class FeedbackDto {
    private Long id;
    private Long complaintId;
    private String ticketNumber;
    private Long studentId;
    private String studentName;
    private Integer rating;
    private String comments;
    private Integer cycleNumber = 1;
    private LocalDateTime createdAt;

    public FeedbackDto() {}

    public FeedbackDto(Long id, Long complaintId, String ticketNumber, Long studentId, String studentName, Integer cycleNumber, Integer rating, String comments, LocalDateTime createdAt) {
        this.id = id;
        this.complaintId = complaintId;
        this.ticketNumber = ticketNumber;
        this.studentId = studentId;
        this.studentName = studentName;
        this.cycleNumber = cycleNumber != null ? cycleNumber : 1;
        this.rating = rating;
        this.comments = comments;
        this.createdAt = createdAt;
    }

    public FeedbackDto(Long id, Long complaintId, String ticketNumber, Long studentId, String studentName, Integer rating, String comments, LocalDateTime createdAt) {
        this(id, complaintId, ticketNumber, studentId, studentName, 1, rating, comments, createdAt);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getComplaintId() { return complaintId; }
    public void setComplaintId(Long complaintId) { this.complaintId = complaintId; }

    public String getTicketNumber() { return ticketNumber; }
    public void setTicketNumber(String ticketNumber) { this.ticketNumber = ticketNumber; }

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public Integer getCycleNumber() { return cycleNumber != null ? cycleNumber : 1; }
    public void setCycleNumber(Integer cycleNumber) { this.cycleNumber = cycleNumber != null ? cycleNumber : 1; }

    public Integer getRating() { return rating; }
    public void setRating(Integer rating) { this.rating = rating; }

    public String getComments() { return comments; }
    public void setComments(String comments) { this.comments = comments; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public static FeedbackDtoBuilder builder() {
        return new FeedbackDtoBuilder();
    }

    public static class FeedbackDtoBuilder {
        private Long id;
        private Long complaintId;
        private String ticketNumber;
        private Long studentId;
        private String studentName;
        private Integer cycleNumber = 1;
        private Integer rating;
        private String comments;
        private LocalDateTime createdAt;

        public FeedbackDtoBuilder id(Long id) { this.id = id; return this; }
        public FeedbackDtoBuilder complaintId(Long complaintId) { this.complaintId = complaintId; return this; }
        public FeedbackDtoBuilder ticketNumber(String ticketNumber) { this.ticketNumber = ticketNumber; return this; }
        public FeedbackDtoBuilder studentId(Long studentId) { this.studentId = studentId; return this; }
        public FeedbackDtoBuilder studentName(String studentName) { this.studentName = studentName; return this; }
        public FeedbackDtoBuilder cycleNumber(Integer cycleNumber) { this.cycleNumber = cycleNumber; return this; }
        public FeedbackDtoBuilder rating(Integer rating) { this.rating = rating; return this; }
        public FeedbackDtoBuilder comments(String comments) { this.comments = comments; return this; }
        public FeedbackDtoBuilder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }

        public FeedbackDto build() {
            return new FeedbackDto(id, complaintId, ticketNumber, studentId, studentName, cycleNumber, rating, comments, createdAt);
        }
    }
}
