package com.campus.grievance.repository;

import com.campus.grievance.entity.Faculty;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FacultyRepository extends JpaRepository<Faculty, Long> {

    Optional<Faculty> findByFacultyId(String facultyId);

    Optional<Faculty> findByEmail(String email);

    boolean existsByFacultyId(String facultyId);

    boolean existsByFacultyIdAndIdNot(String facultyId, Long id);

    boolean existsByEmail(String email);

    boolean existsByEmailAndIdNot(String email, Long id);

    List<Faculty> findByIsActiveTrue();

    List<Faculty> findByIsActiveTrueAndCategory(String category);

    List<Faculty> findByIsActiveTrueAndDepartmentId(Long departmentId);

    List<Faculty> findByIsActiveTrueAndCategoryAndDepartmentId(String category, Long departmentId);

    List<Faculty> findByCategory(String category);

    List<Faculty> findByDepartmentId(Long departmentId);
}
