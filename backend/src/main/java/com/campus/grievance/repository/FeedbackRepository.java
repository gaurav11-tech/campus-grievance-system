package com.campus.grievance.repository;

import com.campus.grievance.entity.Feedback;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FeedbackRepository extends JpaRepository<Feedback, Long> {
    Optional<Feedback> findByComplaintId(Long complaintId);
    Optional<Feedback> findByComplaintIdAndCycleNumber(Long complaintId, Integer cycleNumber);
    Optional<Feedback> findFirstByComplaintIdOrderByCycleNumberDesc(Long complaintId);

    Boolean existsByComplaintId(Long complaintId);
    Boolean existsByComplaintIdAndCycleNumber(Long complaintId, Integer cycleNumber);

    List<Feedback> findByComplaintIdOrderByCycleNumberAsc(Long complaintId);

    @Query("SELECT AVG(f.rating) FROM Feedback f")
    Double getAverageRating();
}
