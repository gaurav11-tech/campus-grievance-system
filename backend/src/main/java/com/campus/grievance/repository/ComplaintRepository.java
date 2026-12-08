package com.campus.grievance.repository;

import com.campus.grievance.entity.Complaint;
import com.campus.grievance.entity.Status;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ComplaintRepository extends JpaRepository<Complaint, Long> {

    List<Complaint> findByStudentIdOrderByCreatedAtDesc(Long studentId);
    Page<Complaint> findByStudentIdOrderByCreatedAtDesc(Long studentId, Pageable pageable);

    List<Complaint> findByDepartmentIdOrderByCreatedAtDesc(Long departmentId);
    Page<Complaint> findByDepartmentIdOrderByCreatedAtDesc(Long departmentId, Pageable pageable);

    Page<Complaint> findByDepartmentIdAndStatus(Long departmentId, Status status, Pageable pageable);

    List<Complaint> findByStatus(Status status);

    List<Complaint> findByIsEscalatedTrueOrderByEscalatedAtDesc();

    @Query("SELECT c FROM Complaint c WHERE c.status = :status AND c.isEscalated = false AND c.updatedAt <= :thresholdDate")
    List<Complaint> findOverdueComplaintsForEscalation(@Param("status") Status status, @Param("thresholdDate") LocalDateTime thresholdDate);

    // Dashboard Statistics Queries
    long countByStatus(Status status);
    long countByDepartmentId(Long departmentId);
    long countByDepartmentIdAndStatus(Long departmentId, Status status);
    long countByIsEscalatedTrue();

    // Analytics Aggregations
    @Query("SELECT c.category.name, COUNT(c) FROM Complaint c GROUP BY c.category.name")
    List<Object[]> countComplaintsByCategory();

    @Query("SELECT c.department.name, COUNT(c) FROM Complaint c GROUP BY c.department.name")
    List<Object[]> countComplaintsByDepartment();

    @Query("SELECT c.department.name, COUNT(c) FROM Complaint c WHERE c.isEscalated = true GROUP BY c.department.name")
    List<Object[]> countEscalationsByDepartment();
}
