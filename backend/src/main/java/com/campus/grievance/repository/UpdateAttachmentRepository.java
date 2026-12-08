package com.campus.grievance.repository;

import com.campus.grievance.entity.UpdateAttachment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UpdateAttachmentRepository extends JpaRepository<UpdateAttachment, Long> {

    List<UpdateAttachment> findByUpdateIdOrderByCreatedAtAsc(Long updateId);
}
