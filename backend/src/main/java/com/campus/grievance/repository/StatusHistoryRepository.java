package com.campus.grievance.repository;

import com.campus.grievance.entity.Status;
import com.campus.grievance.entity.StatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StatusHistoryRepository extends JpaRepository<StatusHistory, Long> {
    List<StatusHistory> findByComplaintIdOrderByCreatedAtAsc(Long complaintId);
    Optional<StatusHistory> findFirstByComplaintIdAndNewStatusOrderByCreatedAtDesc(Long complaintId, Status newStatus);
    Optional<StatusHistory> findFirstByComplaintIdAndNewStatusAndCycleNumberOrderByCreatedAtDesc(Long complaintId, Status newStatus, Integer cycleNumber);
}
