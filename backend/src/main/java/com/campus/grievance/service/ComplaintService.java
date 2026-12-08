package com.campus.grievance.service;

import com.campus.grievance.dto.*;
import com.campus.grievance.entity.*;
import com.campus.grievance.exception.BusinessRuleViolationException;
import com.campus.grievance.exception.ResourceNotFoundException;
import com.campus.grievance.exception.UnauthorizedException;
import com.campus.grievance.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

@Service
public class ComplaintService {

    private final ComplaintRepository complaintRepository;
    private final ComplaintCategoryRepository categoryRepository;
    private final StatusHistoryRepository statusHistoryRepository;
    private final UserRepository userRepository;
    private final FeedbackRepository feedbackRepository;
    private final NotificationService notificationService;
    private final ComplaintRoutingService routingService;
    private final FacultyRepository facultyRepository;
    private final ComplaintUpdateService complaintUpdateService;

    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(ComplaintService.class);

    @Autowired
    public ComplaintService(ComplaintRepository complaintRepository,
                            ComplaintCategoryRepository categoryRepository,
                            StatusHistoryRepository statusHistoryRepository,
                            UserRepository userRepository,
                            FeedbackRepository feedbackRepository,
                            NotificationService notificationService,
                            ComplaintRoutingService routingService,
                            FacultyRepository facultyRepository,
                            ComplaintUpdateService complaintUpdateService) {
        this.complaintRepository = complaintRepository;
        this.categoryRepository = categoryRepository;
        this.statusHistoryRepository = statusHistoryRepository;
        this.userRepository = userRepository;
        this.feedbackRepository = feedbackRepository;
        this.notificationService = notificationService;
        this.routingService = routingService;
        this.facultyRepository = facultyRepository;
        this.complaintUpdateService = complaintUpdateService;
    }

    public ComplaintService(ComplaintRepository complaintRepository,
                            ComplaintCategoryRepository categoryRepository,
                            StatusHistoryRepository statusHistoryRepository,
                            UserRepository userRepository,
                            FeedbackRepository feedbackRepository,
                            NotificationService notificationService,
                            ComplaintRoutingService routingService,
                            FacultyRepository facultyRepository) {
        this(complaintRepository, categoryRepository, statusHistoryRepository, userRepository,
             feedbackRepository, notificationService, routingService, facultyRepository, null);
    }

    public ComplaintService(ComplaintRepository complaintRepository,
                            ComplaintCategoryRepository categoryRepository,
                            StatusHistoryRepository statusHistoryRepository,
                            UserRepository userRepository,
                            FeedbackRepository feedbackRepository,
                            NotificationService notificationService,
                            ComplaintRoutingService routingService) {
        this(complaintRepository, categoryRepository, statusHistoryRepository, userRepository,
             feedbackRepository, notificationService, routingService, null, null);
    }

    @Transactional
    public ComplaintResponseDto createComplaint(ComplaintCreateRequest request, String photoUrl, User student) {
        if (student.getRole() != Role.STUDENT) {
            throw new BusinessRuleViolationException("Only students are authorized to submit complaints");
        }

        ComplaintCategory category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("ComplaintCategory", "id", request.getCategoryId()));

        String subtype = request.getSubtype();
        Faculty targetFaculty = null;

        boolean isPersonComplaint = subtype != null && subtype.toLowerCase().contains("complaint against");

        if (isPersonComplaint) {
            if (request.getFacultyId() == null) {
                throw new BusinessRuleViolationException("Person selection is required when filing a complaint against a specific staff member");
            }
            if (facultyRepository != null) {
                targetFaculty = facultyRepository.findById(request.getFacultyId())
                        .orElseThrow(() -> new ResourceNotFoundException("Staff/Faculty", "id", request.getFacultyId()));
                if (!Boolean.TRUE.equals(targetFaculty.getIsActive())) {
                    throw new BusinessRuleViolationException("Selected staff member is inactive and cannot be assigned to new complaints");
                }
                if (student.getEmail() != null && student.getEmail().equalsIgnoreCase(targetFaculty.getEmail())) {
                    throw new BusinessRuleViolationException("A complaint cannot be assigned to or filed against yourself");
                }
            }
        } else if (request.getFacultyId() != null && facultyRepository != null) {
            targetFaculty = facultyRepository.findById(request.getFacultyId()).orElse(null);
        }

        // Centralized routing service determines target department
        Department assignedDepartment = routingService.determineTargetDepartment(category);

        String ticketNumber = generateTicketNumber();

        Complaint complaint = Complaint.builder()
                .ticketNumber(ticketNumber)
                .student(student)
                .category(category)
                .department(assignedDepartment)
                .faculty(targetFaculty)
                .subtype(subtype)
                .title(request.getTitle())
                .description(request.getDescription())
                .attachmentUrl(photoUrl)
                .priority(request.getPriority() != null ? request.getPriority() : Priority.MEDIUM)
                .status(Status.ASSIGNED)
                .isEscalated(false)
                .cycleNumber(1)
                .reopenCount(0)
                .build();

        Complaint savedComplaint = complaintRepository.save(complaint);

        // Audit Trail: 1) Complaint Raised, 2) Auto-Routed to Department
        recordStatusHistory(savedComplaint, null, Status.RAISED, student, "Complaint submitted by student");
        recordStatusHistory(savedComplaint, Status.RAISED, Status.ASSIGNED, student, "Auto-routed to " + assignedDepartment.getName());

        List<User> staffMembers = userRepository.findByDepartmentId(assignedDepartment.getId());
        for (User staff : staffMembers) {
            notificationService.createNotification(
                    staff,
                    "New Complaint Assigned",
                    "New complaint ticket " + ticketNumber + " (" + savedComplaint.getTitle() + ") assigned to " + assignedDepartment.getName(),
                    savedComplaint.getId()
            );
        }

        return mapToResponseDto(savedComplaint);
    }

    @Transactional(readOnly = true)
    public List<ComplaintResponseDto> getStudentComplaints(User student) {
        return complaintRepository.findByStudentIdOrderByCreatedAtDesc(student.getId())
                .stream()
                .map(this::mapToResponseDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ComplaintResponseDto> getStaffDepartmentComplaints(User staff) {
        if (staff.getDepartment() == null) {
            throw new BusinessRuleViolationException("Staff member is not assigned to any department");
        }
        return complaintRepository.findByDepartmentIdOrderByCreatedAtDesc(staff.getDepartment().getId())
                .stream()
                .filter(c -> {
                    if (c.getFaculty() != null && staff.getEmail() != null) {
                        return !staff.getEmail().equalsIgnoreCase(c.getFaculty().getEmail());
                    }
                    return true;
                })
                .map(this::mapToResponseDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ComplaintResponseDto> getAllComplaintsForAdmin() {
        return complaintRepository.findAll()
                .stream()
                .map(this::mapToResponseDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ComplaintResponseDto> getEscalatedComplaints() {
        return complaintRepository.findByIsEscalatedTrueOrderByEscalatedAtDesc()
                .stream()
                .map(this::mapToResponseDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ComplaintResponseDto getComplaintById(Long id, User currentUser) {
        Complaint complaint = complaintRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint", "id", id));

        validateUserAccess(complaint, currentUser);

        return mapToResponseDto(complaint);
    }

    @Transactional
    public ComplaintResponseDto assignFacultyToComplaint(Long complaintId, ComplaintFacultyAssignRequest request, User currentUser) {
        if (currentUser.getRole() == Role.STUDENT) {
            throw new UnauthorizedException("Students are not authorized to assign faculty members to complaints");
        }

        Complaint complaint = complaintRepository.findById(complaintId)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint", "id", complaintId));

        validateUserAccess(complaint, currentUser);

        Faculty oldFaculty = complaint.getFaculty();
        Faculty targetFaculty = null;

        if (request != null && request.getFacultyId() != null) {
            Long targetFacultyId = request.getFacultyId();
            if (facultyRepository == null) {
                throw new BusinessRuleViolationException("Faculty repository is not available");
            }

            targetFaculty = facultyRepository.findById(targetFacultyId)
                    .orElseThrow(() -> new ResourceNotFoundException("Staff/Faculty", "id", targetFacultyId));

            if (!Boolean.TRUE.equals(targetFaculty.getIsActive())) {
                throw new BusinessRuleViolationException("Selected staff member is inactive and cannot be assigned to complaints");
            }

            if (complaint.getStudent() != null && complaint.getStudent().getEmail() != null &&
                    complaint.getStudent().getEmail().equalsIgnoreCase(targetFaculty.getEmail())) {
                throw new BusinessRuleViolationException("A complaint cannot be assigned to or filed against yourself");
            }

            if (currentUser.getRole() == Role.STAFF) {
                if (targetFaculty.getDepartment() != null && complaint.getDepartment() != null &&
                        !targetFaculty.getDepartment().getId().equals(complaint.getDepartment().getId())) {
                    throw new BusinessRuleViolationException("Staff can only assign faculty members belonging to their department (" + complaint.getDepartment().getName() + ")");
                }
            }
        }

        complaint.setFaculty(targetFaculty);
        Complaint updatedComplaint = complaintRepository.save(complaint);

        StringBuilder timelineMsg = new StringBuilder();
        if (oldFaculty == null && targetFaculty != null) {
            timelineMsg.append("Faculty assigned: ").append(targetFaculty.getFullName());
            if (targetFaculty.getFacultyId() != null) {
                timelineMsg.append(" (").append(targetFaculty.getFacultyId()).append(")");
            }
        } else if (oldFaculty != null && targetFaculty != null && !oldFaculty.getId().equals(targetFaculty.getId())) {
            timelineMsg.append("Faculty reassigned from ").append(oldFaculty.getFullName());
            if (oldFaculty.getFacultyId() != null) {
                timelineMsg.append(" (").append(oldFaculty.getFacultyId()).append(")");
            }
            timelineMsg.append(" to ").append(targetFaculty.getFullName());
            if (targetFaculty.getFacultyId() != null) {
                timelineMsg.append(" (").append(targetFaculty.getFacultyId()).append(")");
            }
        } else if (oldFaculty != null && targetFaculty == null) {
            timelineMsg.append("Faculty assignment removed (previously: ").append(oldFaculty.getFullName()).append(")");
        } else if (oldFaculty != null && targetFaculty != null && oldFaculty.getId().equals(targetFaculty.getId())) {
            timelineMsg.append("Faculty assignment confirmed: ").append(targetFaculty.getFullName());
        } else {
            timelineMsg.append("Faculty assignment updated");
        }

        if (request != null && request.getRemarks() != null && !request.getRemarks().trim().isEmpty()) {
            timelineMsg.append(". Remarks: ").append(request.getRemarks().trim());
        }

        if (complaintUpdateService != null) {
            try {
                ComplaintUpdateCreateRequest updateReq = new ComplaintUpdateCreateRequest();
                updateReq.setUpdateType(UpdateType.PUBLIC_UPDATE);
                updateReq.setMessage(timelineMsg.toString());
                updateReq.setIsInternal(false);
                complaintUpdateService.addComplaintUpdate(complaintId, updateReq, null, currentUser);
            } catch (Exception e) {
                log.warn("Failed to log timeline update for faculty assignment: {}", e.getMessage());
            }
        }

        // Send notifications for faculty assignment/reassignment
        if (notificationService != null) {
            try {
                if (oldFaculty == null && targetFaculty != null) {
                    // Initial assignment: Notify Student
                    if (complaint.getStudent() != null) {
                        notificationService.createNotification(
                                complaint.getStudent(),
                                "Faculty Assigned to Your Complaint",
                                "Complaint ticket " + complaint.getTicketNumber() + " has been assigned to " + targetFaculty.getFullName() + ".",
                                complaint.getId()
                        );
                    }
                    // Notify Assigned Faculty User (if associated user account exists)
                    if (targetFaculty.getEmail() != null && userRepository != null) {
                        userRepository.findByEmail(targetFaculty.getEmail()).ifPresent(assignedUser -> {
                            notificationService.createNotification(
                                    assignedUser,
                                    "Complaint Assigned to You",
                                    "Complaint ticket " + complaint.getTicketNumber() + " has been assigned to you.",
                                    complaint.getId()
                            );
                        });
                    }
                } else if (oldFaculty != null && targetFaculty != null && !oldFaculty.getId().equals(targetFaculty.getId())) {
                    // Reassignment: Notify Student
                    if (complaint.getStudent() != null) {
                        notificationService.createNotification(
                                complaint.getStudent(),
                                "Faculty Reassigned",
                                "Faculty for complaint ticket " + complaint.getTicketNumber() + " has been reassigned to " + targetFaculty.getFullName() + ".",
                                complaint.getId()
                        );
                    }
                    // Notify New Assigned Faculty User
                    if (targetFaculty.getEmail() != null && userRepository != null) {
                        userRepository.findByEmail(targetFaculty.getEmail()).ifPresent(assignedUser -> {
                            notificationService.createNotification(
                                    assignedUser,
                                    "Complaint Assigned to You",
                                    "Complaint ticket " + complaint.getTicketNumber() + " has been assigned to you.",
                                    complaint.getId()
                            );
                        });
                    }
                }
            } catch (Exception e) {
                log.warn("Failed to send notification for faculty assignment: {}", e.getMessage());
            }
        }

        return mapToResponseDto(updatedComplaint);
    }

    @Transactional
    public ComplaintResponseDto updateComplaintStatus(Long id, ComplaintStatusUpdateRequest request, User currentUser) {
        Complaint complaint = complaintRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint", "id", id));

        validateUserAccess(complaint, currentUser);

        Status previousStatus = complaint.getStatus();
        Status newStatus = request.getStatus();

        validateStatusTransition(previousStatus, newStatus);

        complaint.setStatus(newStatus);

        if (newStatus == Status.RESOLVED) {
            complaint.setResolutionRemarks(request.getResolutionRemarks());
            complaint.setResolvedAt(LocalDateTime.now());
        }

        Complaint updatedComplaint = complaintRepository.save(complaint);

        recordStatusHistory(updatedComplaint, previousStatus, newStatus, currentUser, request.getResolutionRemarks());

        notificationService.createNotification(
                complaint.getStudent(),
                "Complaint Status Updated to " + newStatus.name(),
                "Your complaint ticket " + complaint.getTicketNumber() + " status is now " + newStatus.name() + ".",
                complaint.getId()
        );

        return mapToResponseDto(updatedComplaint);
    }

    @Transactional
    public ComplaintResponseDto confirmResolution(Long complaintId, User student) {
        Complaint complaint = complaintRepository.findById(complaintId)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint", "id", complaintId));

        if (!complaint.getStudent().getId().equals(student.getId())) {
            throw new UnauthorizedException("Only the student who filed this complaint can confirm its resolution");
        }

        if (complaint.getStatus() != Status.RESOLVED) {
            throw new BusinessRuleViolationException("Resolution can only be confirmed when complaint is in RESOLVED status");
        }

        Status previousStatus = complaint.getStatus();
        complaint.setStatus(Status.CONFIRMED_RESOLVED);

        Complaint updatedComplaint = complaintRepository.save(complaint);

        recordStatusHistory(updatedComplaint, previousStatus, Status.CONFIRMED_RESOLVED, student, "Student confirmed resolution");

        if (complaintUpdateService != null) {
            try {
                ComplaintUpdateCreateRequest updateReq = new ComplaintUpdateCreateRequest();
                updateReq.setUpdateType(UpdateType.PUBLIC_UPDATE);
                updateReq.setMessage("Resolution confirmed by student.");
                updateReq.setIsInternal(false);
                complaintUpdateService.addComplaintUpdate(complaintId, updateReq, null, student);
            } catch (Exception e) {
                log.warn("Failed to log public timeline update for resolution confirmation: {}", e.getMessage());
            }
        }

        List<User> staffMembers = userRepository.findByDepartmentId(complaint.getDepartment().getId());
        for (User staff : staffMembers) {
            notificationService.createNotification(
                    staff,
                    "Complaint Resolution Confirmed",
                    "Student has confirmed resolution for complaint ticket " + complaint.getTicketNumber() + ".",
                    complaint.getId()
            );
        }

        return mapToResponseDto(updatedComplaint);
    }

    @Transactional
    public ComplaintResponseDto requestReopen(Long complaintId, ReopenRequestDto request, List<org.springframework.web.multipart.MultipartFile> attachments, User student) {
        Complaint complaint = complaintRepository.findById(complaintId)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint", "id", complaintId));

        if (!complaint.getStudent().getId().equals(student.getId())) {
            throw new UnauthorizedException("Only the student who filed this complaint can request to reopen it");
        }

        if (complaint.getStatus() == Status.REOPEN_REQUESTED) {
            throw new BusinessRuleViolationException("A reopen request is already pending review for this complaint");
        }

        if (complaint.getStatus() != Status.RESOLVED && complaint.getStatus() != Status.CONFIRMED_RESOLVED) {
            throw new BusinessRuleViolationException("Reopen request can only be submitted when complaint is in RESOLVED or CONFIRMED_RESOLVED status");
        }

        if (request == null || request.getReason() == null || request.getReason().trim().isEmpty()) {
            throw new BusinessRuleViolationException("A valid reason is required to request reopening a complaint");
        }

        String reason = request.getReason().trim();
        Status previousStatus = complaint.getStatus();

        complaint.setStatus(Status.REOPEN_REQUESTED);
        complaint.setReopenReason(reason);

        Complaint updatedComplaint = complaintRepository.save(complaint);

        recordStatusHistory(updatedComplaint, previousStatus, Status.REOPEN_REQUESTED, student, "Student requested reopen: " + reason);

        if (complaintUpdateService != null) {
            ComplaintUpdateCreateRequest updateReq = new ComplaintUpdateCreateRequest();
            updateReq.setUpdateType(UpdateType.REOPEN_REQUEST);
            updateReq.setMessage("Reopen requested by student: " + reason);
            updateReq.setIsInternal(false);
            complaintUpdateService.addComplaintUpdate(complaintId, updateReq, attachments, student);
        }

        List<User> admins = userRepository.findByRole(Role.ADMIN);
        for (User admin : admins) {
            notificationService.createNotification(
                    admin,
                    "Reopen Request Pending Review",
                    "Student requested reopening for ticket " + complaint.getTicketNumber() + " (" + complaint.getTitle() + "). Reason: " + reason,
                    complaint.getId()
            );
        }

        return mapToResponseDto(updatedComplaint);
    }

    @Transactional
    public ComplaintResponseDto reviewReopenRequest(Long complaintId, ReopenReviewRequestDto request, User adminUser) {
        if (adminUser.getRole() != Role.ADMIN) {
            throw new UnauthorizedException("Only administrators can review reopen requests");
        }

        Complaint complaint = complaintRepository.findById(complaintId)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint", "id", complaintId));

        if (complaint.getStatus() != Status.REOPEN_REQUESTED) {
            throw new BusinessRuleViolationException("Complaint ticket " + complaint.getTicketNumber() + " is not pending a reopen request review");
        }

        if (request == null || request.getAction() == null) {
            throw new BusinessRuleViolationException("Review action (APPROVE or REJECT) is required");
        }

        Status previousStatus = complaint.getStatus();
        String remarks = request.getRemarks() != null ? request.getRemarks().trim() : "";

        if (request.getAction() == ReopenReviewAction.APPROVE) {
            complaint.setCycleNumber(complaint.getCycleNumber() + 1);
            complaint.setReopenCount(complaint.getReopenCount() + 1);
            complaint.setIsEscalated(false);
            complaint.setEscalatedAt(null);
            complaint.setStatus(Status.REOPENED);

            Complaint updatedComplaint = complaintRepository.save(complaint);

            recordStatusHistory(updatedComplaint, previousStatus, Status.REOPENED, adminUser,
                    "Reopen request approved by admin" + (remarks.isEmpty() ? "" : ": " + remarks));

            if (complaintUpdateService != null) {
                try {
                    ComplaintUpdateCreateRequest updateReq = new ComplaintUpdateCreateRequest();
                    updateReq.setUpdateType(UpdateType.PUBLIC_UPDATE);
                    updateReq.setMessage("Admin approved reopen request. Complaint entered resolution cycle " + updatedComplaint.getCycleNumber() + "." + (remarks.isEmpty() ? "" : " Admin remarks: " + remarks));
                    updateReq.setIsInternal(false);
                    complaintUpdateService.addComplaintUpdate(complaintId, updateReq, null, adminUser);
                } catch (Exception e) {
                    log.warn("Failed to create timeline update for reopen approval: {}", e.getMessage());
                }
            }

            notificationService.createNotification(
                    complaint.getStudent(),
                    "Reopen Request Approved",
                    "Your reopen request for ticket " + complaint.getTicketNumber() + " (" + complaint.getTitle() + ") has been approved by admin. Complaint is now reopened (Cycle " + updatedComplaint.getCycleNumber() + ").",
                    complaint.getId()
            );

            List<User> staffMembers = userRepository.findByDepartmentId(complaint.getDepartment().getId());
            for (User staff : staffMembers) {
                notificationService.createNotification(
                        staff,
                        "Complaint Reopened",
                        "Ticket " + complaint.getTicketNumber() + " (" + complaint.getTitle() + ") has been reopened by admin (Cycle " + updatedComplaint.getCycleNumber() + ").",
                        complaint.getId()
                );
            }

            return mapToResponseDto(updatedComplaint);
        } else if (request.getAction() == ReopenReviewAction.REJECT) {
            complaint.setStatus(Status.CONFIRMED_RESOLVED);

            Complaint updatedComplaint = complaintRepository.save(complaint);

            recordStatusHistory(updatedComplaint, previousStatus, Status.CONFIRMED_RESOLVED, adminUser,
                    "Reopen request rejected by admin" + (remarks.isEmpty() ? "" : ": " + remarks));

            if (complaintUpdateService != null) {
                try {
                    ComplaintUpdateCreateRequest updateReq = new ComplaintUpdateCreateRequest();
                    updateReq.setUpdateType(UpdateType.PUBLIC_UPDATE);
                    updateReq.setMessage("Admin rejected reopen request. Resolution confirmed." + (remarks.isEmpty() ? "" : " Admin remarks: " + remarks));
                    updateReq.setIsInternal(false);
                    complaintUpdateService.addComplaintUpdate(complaintId, updateReq, null, adminUser);
                } catch (Exception e) {
                    log.warn("Failed to create timeline update for reopen rejection: {}", e.getMessage());
                }
            }

            notificationService.createNotification(
                    complaint.getStudent(),
                    "Reopen Request Reviewed",
                    "Your reopen request for ticket " + complaint.getTicketNumber() + " (" + complaint.getTitle() + ") was reviewed and rejected. Status is confirmed resolved.",
                    complaint.getId()
            );

            return mapToResponseDto(updatedComplaint);
        } else {
            throw new BusinessRuleViolationException("Invalid review action: " + request.getAction());
        }
    }

    @Transactional(readOnly = true)
    public List<StatusHistoryDto> getComplaintHistory(Long complaintId, User currentUser) {
        Complaint complaint = complaintRepository.findById(complaintId)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint", "id", complaintId));

        validateUserAccess(complaint, currentUser);

        return statusHistoryRepository.findByComplaintIdOrderByCreatedAtAsc(complaintId)
                .stream()
                .map(sh -> StatusHistoryDto.builder()
                        .id(sh.getId())
                        .complaintId(sh.getComplaint().getId())
                        .previousStatus(sh.getPreviousStatus())
                        .newStatus(sh.getNewStatus())
                        .changedByUserId(sh.getChangedByUser().getId())
                        .changedByUserName(sh.getChangedByUser().getFullName())
                        .remarks(sh.getRemarks())
                        .cycleNumber(sh.getCycleNumber())
                        .createdAt(sh.getCreatedAt())
                        .build())
                .collect(Collectors.toList());
    }

    private void validateUserAccess(Complaint complaint, User user) {
        if (user.getRole() == Role.ADMIN) {
            return;
        }
        if (user.getRole() == Role.STUDENT && !complaint.getStudent().getId().equals(user.getId())) {
            throw new UnauthorizedException("You are not authorized to access this complaint");
        }
        if (user.getRole() == Role.STAFF) {
            if (user.getDepartment() == null || !complaint.getDepartment().getId().equals(user.getDepartment().getId())) {
                throw new UnauthorizedException("Staff can only access complaints belonging to their assigned department");
            }
            if (complaint.getFaculty() != null && user.getEmail() != null && user.getEmail().equalsIgnoreCase(complaint.getFaculty().getEmail())) {
                throw new UnauthorizedException("Staff member cannot access or handle a complaint filed against themselves");
            }
        }
    }

    private void validateStatusTransition(Status current, Status next) {
        if (current == next) {
            throw new BusinessRuleViolationException("Complaint is already in " + current.name() + " status");
        }
        if (current == Status.CONFIRMED_RESOLVED && next != Status.REOPEN_REQUESTED) {
            throw new BusinessRuleViolationException("Confirmed resolved complaint can only transition to REOPEN_REQUESTED status");
        }
        if (current == Status.RESOLVED && (next != Status.CONFIRMED_RESOLVED && next != Status.REOPEN_REQUESTED)) {
            throw new BusinessRuleViolationException("Resolved complaint can only transition to CONFIRMED_RESOLVED or REOPEN_REQUESTED status");
        }
        if (current == Status.REOPEN_REQUESTED && (next != Status.REOPENED && next != Status.CONFIRMED_RESOLVED)) {
            throw new BusinessRuleViolationException("Reopen requested complaint can only be approved (REOPENED) or rejected (CONFIRMED_RESOLVED)");
        }
        if (current == Status.REOPENED && (next != Status.IN_PROGRESS && next != Status.RESOLVED && next != Status.ESCALATED)) {
            throw new BusinessRuleViolationException("Reopened complaint can only transition to IN_PROGRESS, RESOLVED, or ESCALATED status");
        }
        if (current == Status.RAISED && (next != Status.ASSIGNED && next != Status.IN_PROGRESS && next != Status.RESOLVED)) {
            throw new BusinessRuleViolationException("Raised complaint can only be updated to ASSIGNED, IN_PROGRESS or RESOLVED status");
        }
        if (current == Status.ASSIGNED && (next != Status.IN_PROGRESS && next != Status.RESOLVED)) {
            throw new BusinessRuleViolationException("Assigned complaint can only be updated to IN_PROGRESS or RESOLVED status");
        }
        if (current == Status.IN_PROGRESS && (next != Status.RESOLVED && next != Status.ESCALATED)) {
            throw new BusinessRuleViolationException("In-progress complaint can only be updated to RESOLVED or ESCALATED");
        }
        if (current == Status.ESCALATED && (next != Status.IN_PROGRESS && next != Status.RESOLVED)) {
            throw new BusinessRuleViolationException("Escalated complaint can only be updated to IN_PROGRESS or RESOLVED");
        }
    }

    private void recordStatusHistory(Complaint complaint, Status prev, Status next, User user, String remarks) {
        StatusHistory history = StatusHistory.builder()
                .complaint(complaint)
                .previousStatus(prev)
                .newStatus(next)
                .changedByUser(user)
                .remarks(remarks)
                .cycleNumber(complaint.getCycleNumber())
                .build();
        statusHistoryRepository.save(history);
    }

    private String generateTicketNumber() {
        String datePrefix = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMM"));
        int randomSuffix = new Random().nextInt(9000) + 1000;
        return "CG-" + datePrefix + "-" + randomSuffix;
    }

    public ComplaintResponseDto mapToResponseDto(Complaint complaint) {
        FeedbackDto feedbackDto = feedbackRepository.findByComplaintIdAndCycleNumber(complaint.getId(), complaint.getCycleNumber())
                .map(f -> FeedbackDto.builder()
                        .id(f.getId())
                        .complaintId(f.getComplaint().getId())
                        .ticketNumber(complaint.getTicketNumber())
                        .studentId(f.getStudent().getId())
                        .studentName(f.getStudent().getFullName())
                        .cycleNumber(f.getCycleNumber())
                        .rating(f.getRating())
                        .comments(f.getComments())
                        .createdAt(f.getCreatedAt())
                        .build())
                .orElse(null);

        return ComplaintResponseDto.builder()
                .id(complaint.getId())
                .ticketNumber(complaint.getTicketNumber())
                .studentId(complaint.getStudent().getId())
                .studentName(complaint.getStudent().getFullName())
                .studentEmail(complaint.getStudent().getEmail())
                .categoryId(complaint.getCategory().getId())
                .categoryName(complaint.getCategory().getName())
                .departmentId(complaint.getDepartment().getId())
                .departmentName(complaint.getDepartment().getName())
                .facultyId(complaint.getFaculty() != null ? complaint.getFaculty().getId() : null)
                .facultyName(complaint.getFaculty() != null ? complaint.getFaculty().getFullName() : null)
                .facultyCode(complaint.getFaculty() != null ? complaint.getFaculty().getFacultyId() : null)
                .facultyDesignation(complaint.getFaculty() != null ? complaint.getFaculty().getDesignation() : null)
                .facultyEmail(complaint.getFaculty() != null ? complaint.getFaculty().getEmail() : null)
                .subtype(complaint.getSubtype())
                .title(complaint.getTitle())
                .description(complaint.getDescription())
                .attachmentUrl(complaint.getAttachmentUrl())
                .priority(complaint.getPriority())
                .status(complaint.getStatus())
                .resolutionRemarks(complaint.getResolutionRemarks())
                .resolvedAt(complaint.getResolvedAt())
                .isEscalated(complaint.getIsEscalated())
                .escalatedAt(complaint.getEscalatedAt())
                .cycleNumber(complaint.getCycleNumber())
                .reopenCount(complaint.getReopenCount())
                .reopenReason(complaint.getReopenReason())
                .createdAt(complaint.getCreatedAt())
                .updatedAt(complaint.getUpdatedAt())
                .feedback(feedbackDto)
                .build();
    }
}
