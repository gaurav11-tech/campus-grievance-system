package com.campus.grievance.service;

import com.campus.grievance.dto.ComplaintUpdateCreateRequest;
import com.campus.grievance.dto.ComplaintUpdateDto;
import com.campus.grievance.dto.UpdateAttachmentDto;
import com.campus.grievance.entity.*;
import com.campus.grievance.exception.BusinessRuleViolationException;
import com.campus.grievance.exception.ResourceNotFoundException;
import com.campus.grievance.exception.UnauthorizedException;
import com.campus.grievance.repository.ComplaintRepository;
import com.campus.grievance.repository.ComplaintUpdateRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ComplaintUpdateService {

    private final ComplaintUpdateRepository updateRepository;
    private final ComplaintRepository complaintRepository;
    private final FileStorageService fileStorageService;

    public ComplaintUpdateService(ComplaintUpdateRepository updateRepository,
                                  ComplaintRepository complaintRepository,
                                  FileStorageService fileStorageService) {
        this.updateRepository = updateRepository;
        this.complaintRepository = complaintRepository;
        this.fileStorageService = fileStorageService;
    }

    @Transactional(readOnly = true)
    public List<ComplaintUpdateDto> getComplaintUpdates(Long complaintId, User currentUser) {
        Complaint complaint = complaintRepository.findById(complaintId)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint", "id", complaintId));

        validateUserAccess(complaint, currentUser);

        List<ComplaintUpdate> updates;
        if (currentUser.getRole() == Role.STUDENT) {
            updates = updateRepository.findByComplaintIdAndIsInternalFalseOrderByCreatedAtAsc(complaintId);
        } else {
            updates = updateRepository.findByComplaintIdOrderByCreatedAtAsc(complaintId);
        }

        return updates.stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ComplaintUpdateDto getUpdateById(Long updateId, User currentUser) {
        ComplaintUpdate update = updateRepository.findById(updateId)
                .orElseThrow(() -> new ResourceNotFoundException("ComplaintUpdate", "id", updateId));

        validateUserAccess(update.getComplaint(), currentUser);

        if (currentUser.getRole() == Role.STUDENT && Boolean.TRUE.equals(update.getIsInternal())) {
            throw new UnauthorizedException("Students cannot view internal notes");
        }

        return mapToDto(update);
    }

    @Transactional
    public ComplaintUpdateDto addStaffUpdate(Long complaintId,
                                             ComplaintUpdateCreateRequest request,
                                             List<MultipartFile> attachmentFiles,
                                             User currentUser) {
        if (currentUser.getRole() == Role.STUDENT) {
            throw new UnauthorizedException("Students cannot create staff updates");
        }
        return addComplaintUpdate(complaintId, request, attachmentFiles, currentUser);
    }

    @Transactional
    public ComplaintUpdateDto addComplaintUpdate(Long complaintId,
                                                 ComplaintUpdateCreateRequest request,
                                                 List<MultipartFile> attachmentFiles,
                                                 User currentUser) {
        Complaint complaint = complaintRepository.findById(complaintId)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint", "id", complaintId));

        validateUserAccess(complaint, currentUser);

        if (request == null) {
            throw new BusinessRuleViolationException("Update request body is required");
        }

        if (request.getMessage() == null || request.getMessage().trim().isEmpty()) {
            throw new BusinessRuleViolationException("Update message is required and cannot be empty");
        }

        UpdateType updateType = request.getUpdateType() != null ? request.getUpdateType() : UpdateType.PUBLIC_UPDATE;
        boolean isInternal = Boolean.TRUE.equals(request.getIsInternal());

        if (currentUser.getRole() == Role.STUDENT) {
            if (isInternal || updateType == UpdateType.INTERNAL_NOTE) {
                throw new BusinessRuleViolationException("Students cannot create internal notes");
            }
            isInternal = false;
        }

        if (updateType == UpdateType.INTERNAL_NOTE) {
            isInternal = true;
        }

        ComplaintUpdate update = ComplaintUpdate.builder()
                .complaint(complaint)
                .user(currentUser)
                .updateType(updateType)
                .message(request.getMessage().trim())
                .isInternal(isInternal)
                .build();

        List<String> storedFileUrls = new ArrayList<>();
        try {
            if (attachmentFiles != null && !attachmentFiles.isEmpty()) {
                for (MultipartFile file : attachmentFiles) {
                    if (file != null && !file.isEmpty()) {
                        String fileUrl = fileStorageService.storeFile(file);
                        if (fileUrl != null) {
                            storedFileUrls.add(fileUrl);
                            String fileName = file.getOriginalFilename() != null ?
                                    org.springframework.util.StringUtils.cleanPath(file.getOriginalFilename()) : "attachment";
                            UpdateAttachment attachment = UpdateAttachment.builder()
                                    .fileUrl(fileUrl)
                                    .fileName(fileName)
                                    .fileSize(file.getSize())
                                    .build();
                            update.addAttachment(attachment);
                        }
                    }
                }
            }

            ComplaintUpdate savedUpdate = updateRepository.save(update);
            return mapToDto(savedUpdate);
        } catch (RuntimeException ex) {
            for (String url : storedFileUrls) {
                try {
                    fileStorageService.deleteFile(url);
                } catch (Exception e) {
                    // Ignore secondary cleanup error
                }
            }
            throw ex;
        }
    }

    public void validateUserAccess(Complaint complaint, User user) {
        if (user.getRole() == Role.ADMIN) {
            return;
        }
        if (user.getRole() == Role.STUDENT) {
            if (!complaint.getStudent().getId().equals(user.getId())) {
                throw new UnauthorizedException("You are not authorized to access updates for this complaint");
            }
            return;
        }
        if (user.getRole() == Role.STAFF) {
            if (user.getDepartment() == null || !complaint.getDepartment().getId().equals(user.getDepartment().getId())) {
                throw new UnauthorizedException("Staff can only access updates for complaints belonging to their assigned department");
            }
            if (complaint.getFaculty() != null && user.getEmail() != null && user.getEmail().equalsIgnoreCase(complaint.getFaculty().getEmail())) {
                throw new UnauthorizedException("Staff member cannot access updates for a complaint filed against themselves");
            }
        }
    }

    public ComplaintUpdateDto mapToDto(ComplaintUpdate update) {
        List<UpdateAttachmentDto> attachmentDtos = new ArrayList<>();
        if (update.getAttachments() != null) {
            attachmentDtos = update.getAttachments().stream()
                    .map(att -> UpdateAttachmentDto.builder()
                            .id(att.getId())
                            .updateId(update.getId())
                            .fileUrl(att.getFileUrl())
                            .fileName(att.getFileName())
                            .fileSize(att.getFileSize())
                            .createdAt(att.getCreatedAt())
                            .build())
                    .collect(Collectors.toList());
        }

        return ComplaintUpdateDto.builder()
                .id(update.getId())
                .complaintId(update.getComplaint().getId())
                .userId(update.getUser().getId())
                .userName(update.getUser().getFullName())
                .userRole(update.getUser().getRole().name())
                .updateType(update.getUpdateType())
                .message(update.getMessage())
                .isInternal(update.getIsInternal())
                .createdAt(update.getCreatedAt())
                .attachments(attachmentDtos)
                .build();
    }
}
