package com.campus.grievance.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "feedback")
public class Feedback {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "complaint_id", nullable = false)
    private Complaint complaint;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "student_id", nullable = false)
    private User student;

    @Column(name = "cycle_number", nullable = false)
    private Integer cycleNumber = 1;

    @Column(nullable = false)
    private Integer rating;

    @Column(columnDefinition = "TEXT")
    private String comments;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    public Feedback() {}

    public Feedback(Long id, Complaint complaint, User student, Integer cycleNumber, Integer rating, String comments, LocalDateTime createdAt) {
        this.id = id;
        this.complaint = complaint;
        this.student = student;
        this.cycleNumber = cycleNumber != null ? cycleNumber : 1;
        this.rating = rating;
        this.comments = comments;
        this.createdAt = createdAt;
    }

    public Feedback(Long id, Complaint complaint, User student, Integer rating, String comments, LocalDateTime createdAt) {
        this(id, complaint, student, 1, rating, comments, createdAt);
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Complaint getComplaint() { return complaint; }
    public void setComplaint(Complaint complaint) { this.complaint = complaint; }

    public User getStudent() { return student; }
    public void setStudent(User student) { this.student = student; }

    public Integer getCycleNumber() { return cycleNumber != null ? cycleNumber : 1; }
    public void setCycleNumber(Integer cycleNumber) { this.cycleNumber = cycleNumber != null ? cycleNumber : 1; }

    public Integer getRating() { return rating; }
    public void setRating(Integer rating) { this.rating = rating; }

    public String getComments() { return comments; }
    public void setComments(String comments) { this.comments = comments; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public static FeedbackBuilder builder() {
        return new FeedbackBuilder();
    }

    public static class FeedbackBuilder {
        private Long id;
        private Complaint complaint;
        private User student;
        private Integer cycleNumber = 1;
        private Integer rating;
        private String comments;
        private LocalDateTime createdAt;

        public FeedbackBuilder id(Long id) { this.id = id; return this; }
        public FeedbackBuilder complaint(Complaint complaint) { this.complaint = complaint; return this; }
        public FeedbackBuilder student(User student) { this.student = student; return this; }
        public FeedbackBuilder cycleNumber(Integer cycleNumber) { this.cycleNumber = cycleNumber; return this; }
        public FeedbackBuilder rating(Integer rating) { this.rating = rating; return this; }
        public FeedbackBuilder comments(String comments) { this.comments = comments; return this; }
        public FeedbackBuilder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }

        public Feedback build() {
            Feedback f = new Feedback(id, complaint, student, cycleNumber, rating, comments, createdAt);
            if (this.cycleNumber != null) f.setCycleNumber(this.cycleNumber);
            return f;
        }
    }
}
