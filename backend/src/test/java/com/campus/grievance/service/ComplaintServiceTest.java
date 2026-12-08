package com.campus.grievance.service;

import com.campus.grievance.dto.ComplaintCreateRequest;
import com.campus.grievance.dto.ComplaintFacultyAssignRequest;
import com.campus.grievance.dto.ComplaintResponseDto;
import com.campus.grievance.dto.ComplaintStatusUpdateRequest;
import com.campus.grievance.entity.*;
import com.campus.grievance.exception.BusinessRuleViolationException;
import com.campus.grievance.exception.UnauthorizedException;
import com.campus.grievance.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ComplaintServiceTest {

    @Mock
    private ComplaintRepository complaintRepository;

    @Mock
    private ComplaintCategoryRepository categoryRepository;

    @Mock
    private StatusHistoryRepository statusHistoryRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private FeedbackRepository feedbackRepository;

    @Mock
    private NotificationService notificationService;

    @Mock
    private ComplaintRoutingService routingService;

    @Mock
    private FacultyRepository facultyRepository;

    @Mock
    private ComplaintUpdateService complaintUpdateService;

    @InjectMocks
    private ComplaintService complaintService;

    private User student;
    private User otherStudent;
    private User staff;
    private User academicStaff;
    private User admin;
    private Department hostelDept;
    private Department academicDept;
    private ComplaintCategory hostelCategory;
    private ComplaintCategory academicCategory;
    private Faculty activeFaculty;
    private Faculty activeFaculty2;
    private Faculty inactiveFaculty;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        hostelDept = Department.builder().id(1L).name("Hostel Department").build();
        academicDept = Department.builder().id(3L).name("Academic Department").build();

        hostelCategory = ComplaintCategory.builder()
                .id(1L)
                .name("HOSTEL")
                .defaultDepartment(hostelDept)
                .build();

        academicCategory = ComplaintCategory.builder()
                .id(3L)
                .name("ACADEMIC")
                .defaultDepartment(academicDept)
                .build();

        student = User.builder()
                .id(10L)
                .fullName("Alex Johnson")
                .email("alex@campus.edu")
                .role(Role.STUDENT)
                .build();

        otherStudent = User.builder()
                .id(99L)
                .fullName("Bob Miller")
                .email("bob@campus.edu")
                .role(Role.STUDENT)
                .build();

        staff = User.builder()
                .id(20L)
                .fullName("Hostel Warden")
                .email("staff.hostel@campus.edu")
                .role(Role.STAFF)
                .department(hostelDept)
                .build();

        academicStaff = User.builder()
                .id(25L)
                .fullName("Dean Academic")
                .email("dean.academic@campus.edu")
                .role(Role.STAFF)
                .department(academicDept)
                .build();

        admin = User.builder()
                .id(1L)
                .fullName("System Admin")
                .email("admin@campus.edu")
                .role(Role.ADMIN)
                .build();

        activeFaculty = Faculty.builder()
                .id(1L)
                .facultyId("FAC-CS-101")
                .fullName("Dr. Robert Smith")
                .email("robert.smith@campus.edu")
                .department(academicDept)
                .designation("Professor")
                .isActive(true)
                .build();

        activeFaculty2 = Faculty.builder()
                .id(3L)
                .facultyId("FAC-CS-102")
                .fullName("Dr. Alan Turing")
                .email("alan.turing@campus.edu")
                .department(academicDept)
                .designation("Associate Professor")
                .isActive(true)
                .build();

        inactiveFaculty = Faculty.builder()
                .id(2L)
                .facultyId("FAC-ME-301")
                .fullName("Dr. Sarah Connor")
                .email("sarah.connor@campus.edu")
                .department(academicDept)
                .designation("Senior Lecturer")
                .isActive(false)
                .build();
    }

    @Test
    void createComplaint_AutoRoutsToDepartment_AndSetsStatusAssigned() {
        ComplaintCreateRequest request = new ComplaintCreateRequest();
        request.setTitle("No Hot Water in Room 101");
        request.setCategoryId(1L);
        request.setDescription("Water geyser is not functioning properly.");

        Complaint savedComplaint = Complaint.builder()
                .id(100L)
                .ticketNumber("CG-202609-1001")
                .student(student)
                .category(hostelCategory)
                .department(hostelDept)
                .title(request.getTitle())
                .description(request.getDescription())
                .status(Status.ASSIGNED)
                .build();

        when(categoryRepository.findById(1L)).thenReturn(Optional.of(hostelCategory));
        when(routingService.determineTargetDepartment(hostelCategory)).thenReturn(hostelDept);
        when(complaintRepository.save(any(Complaint.class))).thenReturn(savedComplaint);
        when(userRepository.findByDepartmentId(1L)).thenReturn(Collections.singletonList(staff));

        ComplaintResponseDto result = complaintService.createComplaint(request, null, student);

        assertNotNull(result);
        assertEquals(Status.ASSIGNED, result.getStatus());
        assertEquals("Hostel Department", result.getDepartmentName());
        verify(statusHistoryRepository, times(2)).save(any(StatusHistory.class));
    }

    @Test
    void createAcademicComplaint_GeneralAcademicIssue_Success() {
        ComplaintCreateRequest request = new ComplaintCreateRequest();
        request.setTitle("Curriculum Feedback");
        request.setCategoryId(3L);
        request.setSubtype("General Academic Issue");
        request.setDescription("General query regarding course syllabus");

        Complaint savedComplaint = Complaint.builder()
                .id(102L)
                .ticketNumber("CG-202609-1003")
                .student(student)
                .category(academicCategory)
                .department(academicDept)
                .subtype("General Academic Issue")
                .title(request.getTitle())
                .description(request.getDescription())
                .status(Status.ASSIGNED)
                .build();

        when(categoryRepository.findById(3L)).thenReturn(Optional.of(academicCategory));
        when(routingService.determineTargetDepartment(academicCategory)).thenReturn(academicDept);
        when(complaintRepository.save(any(Complaint.class))).thenReturn(savedComplaint);

        ComplaintResponseDto result = complaintService.createComplaint(request, null, student);

        assertNotNull(result);
        assertEquals("General Academic Issue", result.getSubtype());
        assertNull(result.getFacultyId());
    }

    @Test
    void createAcademicComplaint_WithActiveFaculty_SavesFacultyReference() {
        ComplaintCreateRequest request = new ComplaintCreateRequest();
        request.setTitle("Evaluation Issue in CS301");
        request.setCategoryId(3L);
        request.setSubtype("Complaint Against Faculty");
        request.setDescription("Midterm paper evaluation marks discrepancy");
        request.setFacultyId(1L);

        Complaint savedComplaint = Complaint.builder()
                .id(101L)
                .ticketNumber("CG-202609-1002")
                .student(student)
                .category(academicCategory)
                .department(academicDept)
                .faculty(activeFaculty)
                .subtype("Complaint Against Faculty")
                .title(request.getTitle())
                .description(request.getDescription())
                .status(Status.ASSIGNED)
                .build();

        when(categoryRepository.findById(3L)).thenReturn(Optional.of(academicCategory));
        when(facultyRepository.findById(1L)).thenReturn(Optional.of(activeFaculty));
        when(routingService.determineTargetDepartment(academicCategory)).thenReturn(academicDept);
        when(complaintRepository.save(any(Complaint.class))).thenReturn(savedComplaint);

        ComplaintResponseDto result = complaintService.createComplaint(request, null, student);

        assertNotNull(result);
        assertEquals("Complaint Against Faculty", result.getSubtype());
        assertEquals("Dr. Robert Smith", result.getFacultyName());
        assertEquals("FAC-CS-101", result.getFacultyCode());
    }

    @Test
    void createAcademicComplaint_ComplaintAgainstFaculty_WithoutFacultyId_ThrowsException() {
        ComplaintCreateRequest request = new ComplaintCreateRequest();
        request.setTitle("Faculty Issue without Selection");
        request.setCategoryId(3L);
        request.setSubtype("Complaint Against Faculty");
        request.setDescription("Complaining without selecting faculty");
        request.setFacultyId(null);

        when(categoryRepository.findById(3L)).thenReturn(Optional.of(academicCategory));

        assertThrows(BusinessRuleViolationException.class, () -> complaintService.createComplaint(request, null, student));
    }

    @Test
    void createAcademicComplaint_ComplaintAgainstSelf_ThrowsException() {
        User facultyUser = User.builder()
                .id(50L)
                .fullName("Dr. Robert Smith")
                .email("robert.smith@campus.edu")
                .role(Role.STUDENT)
                .build();

        ComplaintCreateRequest request = new ComplaintCreateRequest();
        request.setTitle("Self Complaint");
        request.setCategoryId(3L);
        request.setSubtype("Complaint Against Faculty");
        request.setDescription("Attempting to file complaint against self");
        request.setFacultyId(1L);

        when(categoryRepository.findById(3L)).thenReturn(Optional.of(academicCategory));
        when(facultyRepository.findById(1L)).thenReturn(Optional.of(activeFaculty));

        assertThrows(BusinessRuleViolationException.class, () -> complaintService.createComplaint(request, null, facultyUser));
    }

    @Test
    void createAcademicComplaint_WithInactiveFaculty_ThrowsBusinessRuleViolationException() {
        ComplaintCreateRequest request = new ComplaintCreateRequest();
        request.setTitle("Evaluation Issue in ME101");
        request.setCategoryId(3L);
        request.setSubtype("Complaint Against Faculty");
        request.setDescription("Discrepancy in lab evaluation");
        request.setFacultyId(2L); // Inactive faculty

        when(categoryRepository.findById(3L)).thenReturn(Optional.of(academicCategory));
        when(facultyRepository.findById(2L)).thenReturn(Optional.of(inactiveFaculty));

        assertThrows(BusinessRuleViolationException.class, () -> complaintService.createComplaint(request, null, student));
    }

    @Test
    void createComplaint_WithInvalidFacultyId_ThrowsResourceNotFoundException() {
        ComplaintCreateRequest request = new ComplaintCreateRequest();
        request.setTitle("Evaluation Issue");
        request.setCategoryId(3L);
        request.setSubtype("Complaint Against Faculty");
        request.setDescription("Exam paper grading inquiry");
        request.setFacultyId(999L); // Non-existent faculty ID

        when(categoryRepository.findById(3L)).thenReturn(Optional.of(academicCategory));
        when(facultyRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(com.campus.grievance.exception.ResourceNotFoundException.class, () -> complaintService.createComplaint(request, null, student));
    }

    @Test
    void updateComplaintStatus_ValidTransition_RaisedToInProgress() {
        Complaint complaint = Complaint.builder()
                .id(100L)
                .ticketNumber("CG-202609-1001")
                .student(student)
                .category(hostelCategory)
                .department(hostelDept)
                .status(Status.RAISED)
                .build();

        ComplaintStatusUpdateRequest request = new ComplaintStatusUpdateRequest();
        request.setStatus(Status.IN_PROGRESS);

        when(complaintRepository.findById(100L)).thenReturn(Optional.of(complaint));
        when(complaintRepository.save(any(Complaint.class))).thenAnswer(i -> i.getArgument(0));

        ComplaintResponseDto result = complaintService.updateComplaintStatus(100L, request, staff);

        assertEquals(Status.IN_PROGRESS, result.getStatus());
        verify(statusHistoryRepository, times(1)).save(any(StatusHistory.class));
    }

    @Test
    void updateComplaintStatus_ValidTransition_InProgressToResolved() {
        Complaint complaint = Complaint.builder()
                .id(100L)
                .ticketNumber("CG-202609-1001")
                .student(student)
                .category(hostelCategory)
                .department(hostelDept)
                .status(Status.IN_PROGRESS)
                .build();

        ComplaintStatusUpdateRequest request = new ComplaintStatusUpdateRequest();
        request.setStatus(Status.RESOLVED);
        request.setResolutionRemarks("Geyser heating element replaced successfully.");

        when(complaintRepository.findById(100L)).thenReturn(Optional.of(complaint));
        when(complaintRepository.save(any(Complaint.class))).thenAnswer(i -> i.getArgument(0));

        ComplaintResponseDto result = complaintService.updateComplaintStatus(100L, request, staff);

        assertEquals(Status.RESOLVED, result.getStatus());
        assertEquals("Geyser heating element replaced successfully.", result.getResolutionRemarks());
        assertNotNull(result.getResolvedAt());
        verify(statusHistoryRepository, times(1)).save(any(StatusHistory.class));
    }

    @Test
    void updateComplaintStatus_InvalidTransition_ThrowsException() {
        Complaint complaint = Complaint.builder()
                .id(100L)
                .student(student)
                .category(hostelCategory)
                .department(hostelDept)
                .status(Status.RESOLVED) // Already resolved
                .build();

        ComplaintStatusUpdateRequest request = new ComplaintStatusUpdateRequest();
        request.setStatus(Status.IN_PROGRESS);

        when(complaintRepository.findById(100L)).thenReturn(Optional.of(complaint));

        assertThrows(BusinessRuleViolationException.class, () -> complaintService.updateComplaintStatus(100L, request, staff));
    }

    @Test
    void getComplaintById_StudentAccessingOtherStudentComplaint_ThrowsUnauthorized() {
        Complaint complaint = Complaint.builder()
                .id(100L)
                .student(student) // Belongs to Alex
                .category(hostelCategory)
                .department(hostelDept)
                .build();

        when(complaintRepository.findById(100L)).thenReturn(Optional.of(complaint));

        // Bob tries to access Alex's complaint
        assertThrows(UnauthorizedException.class, () -> complaintService.getComplaintById(100L, otherStudent));
    }

    @Test
    void getComplaintById_StaffIsTargetFaculty_ThrowsUnauthorized() {
        User facultyStaff = User.builder()
                .id(40L)
                .fullName("Dr. Robert Smith")
                .email("robert.smith@campus.edu")
                .role(Role.STAFF)
                .department(academicDept)
                .build();

        Complaint complaint = Complaint.builder()
                .id(200L)
                .student(student)
                .category(academicCategory)
                .department(academicDept)
                .faculty(activeFaculty)
                .subtype("Complaint Against Faculty")
                .build();

        when(complaintRepository.findById(200L)).thenReturn(Optional.of(complaint));

        assertThrows(UnauthorizedException.class, () -> complaintService.getComplaintById(200L, facultyStaff));
    }

    @Test
    void getStaffDepartmentComplaints_FiltersOutComplaintsAgainstSelf() {
        User facultyStaff = User.builder()
                .id(40L)
                .fullName("Dr. Robert Smith")
                .email("robert.smith@campus.edu")
                .role(Role.STAFF)
                .department(academicDept)
                .build();

        Complaint complaintAgainstSelf = Complaint.builder()
                .id(201L)
                .ticketNumber("CG-202609-2001")
                .student(student)
                .category(academicCategory)
                .department(academicDept)
                .faculty(activeFaculty) // robert.smith@campus.edu
                .subtype("Complaint Against Faculty")
                .title("Complaint against Robert")
                .description("Desc")
                .build();

        Complaint generalComplaint = Complaint.builder()
                .id(202L)
                .ticketNumber("CG-202609-2002")
                .student(student)
                .category(academicCategory)
                .department(academicDept)
                .faculty(null)
                .subtype("General Academic Issue")
                .title("General Academic Issue")
                .description("Desc")
                .build();

        when(complaintRepository.findByDepartmentIdOrderByCreatedAtDesc(3L))
                .thenReturn(java.util.List.of(complaintAgainstSelf, generalComplaint));

        java.util.List<ComplaintResponseDto> result = complaintService.getStaffDepartmentComplaints(facultyStaff);

        assertEquals(1, result.size());
        assertEquals("CG-202609-2002", result.get(0).getTicketNumber());
    }

    @Test
    void assignFacultyToComplaint_AdminCanAssignFaculty_DoesNotChangeStatus() {
        Complaint complaint = Complaint.builder()
                .id(100L)
                .ticketNumber("CG-202609-1001")
                .student(student)
                .category(academicCategory)
                .department(academicDept)
                .status(Status.ASSIGNED)
                .build();

        ComplaintFacultyAssignRequest request = new ComplaintFacultyAssignRequest(1L, "Assigned for review");

        when(complaintRepository.findById(100L)).thenReturn(Optional.of(complaint));
        when(facultyRepository.findById(1L)).thenReturn(Optional.of(activeFaculty));
        when(complaintRepository.save(any(Complaint.class))).thenAnswer(i -> i.getArgument(0));

        ComplaintResponseDto result = complaintService.assignFacultyToComplaint(100L, request, admin);

        assertNotNull(result);
        assertEquals(Status.ASSIGNED, result.getStatus());
        assertEquals("Dr. Robert Smith", result.getFacultyName());
        assertEquals("FAC-CS-101", result.getFacultyCode());
        verify(complaintUpdateService, times(1)).addComplaintUpdate(eq(100L), any(), any(), eq(admin));
        verify(notificationService, times(1)).createNotification(
                eq(student),
                eq("Faculty Assigned to Your Complaint"),
                contains("has been assigned to Dr. Robert Smith"),
                eq(100L)
        );
    }

    @Test
    void assignFacultyToComplaint_TriggersNotificationForAssignedFacultyUser() {
        Complaint complaint = Complaint.builder()
                .id(100L)
                .ticketNumber("CG-202609-1001")
                .student(student)
                .category(academicCategory)
                .department(academicDept)
                .status(Status.ASSIGNED)
                .build();

        ComplaintFacultyAssignRequest request = new ComplaintFacultyAssignRequest(1L, "Assigned for review");

        when(complaintRepository.findById(100L)).thenReturn(Optional.of(complaint));
        when(facultyRepository.findById(1L)).thenReturn(Optional.of(activeFaculty));
        when(complaintRepository.save(any(Complaint.class))).thenAnswer(i -> i.getArgument(0));
        when(userRepository.findByEmail(activeFaculty.getEmail())).thenReturn(Optional.of(academicStaff));

        ComplaintResponseDto result = complaintService.assignFacultyToComplaint(100L, request, admin);

        assertNotNull(result);
        verify(notificationService, times(1)).createNotification(
                eq(academicStaff),
                eq("Complaint Assigned to You"),
                contains("has been assigned to you"),
                eq(100L)
        );
    }

    @Test
    void assignFacultyToComplaint_AdminCanReassignFaculty() {
        Complaint complaint = Complaint.builder()
                .id(100L)
                .ticketNumber("CG-202609-1001")
                .student(student)
                .category(academicCategory)
                .department(academicDept)
                .faculty(activeFaculty)
                .status(Status.IN_PROGRESS)
                .build();

        ComplaintFacultyAssignRequest request = new ComplaintFacultyAssignRequest(3L, "Reassigning to CS102 lead");

        when(complaintRepository.findById(100L)).thenReturn(Optional.of(complaint));
        when(facultyRepository.findById(3L)).thenReturn(Optional.of(activeFaculty2));
        when(complaintRepository.save(any(Complaint.class))).thenAnswer(i -> i.getArgument(0));

        ComplaintResponseDto result = complaintService.assignFacultyToComplaint(100L, request, admin);

        assertNotNull(result);
        assertEquals(Status.IN_PROGRESS, result.getStatus());
        assertEquals("Dr. Alan Turing", result.getFacultyName());
        assertEquals("FAC-CS-102", result.getFacultyCode());
        verify(complaintUpdateService, times(1)).addComplaintUpdate(eq(100L), any(), any(), eq(admin));
        verify(notificationService, times(1)).createNotification(
                eq(student),
                eq("Faculty Reassigned"),
                contains("has been reassigned to Dr. Alan Turing"),
                eq(100L)
        );
    }

    @Test
    void assignFacultyToComplaint_AdminCanUnassignFaculty() {
        Complaint complaint = Complaint.builder()
                .id(100L)
                .ticketNumber("CG-202609-1001")
                .student(student)
                .category(academicCategory)
                .department(academicDept)
                .faculty(activeFaculty)
                .status(Status.ASSIGNED)
                .build();

        ComplaintFacultyAssignRequest request = new ComplaintFacultyAssignRequest(null, "Unassigning faculty");

        when(complaintRepository.findById(100L)).thenReturn(Optional.of(complaint));
        when(complaintRepository.save(any(Complaint.class))).thenAnswer(i -> i.getArgument(0));

        ComplaintResponseDto result = complaintService.assignFacultyToComplaint(100L, request, admin);

        assertNotNull(result);
        assertNull(result.getFacultyId());
        assertNull(result.getFacultyName());
        verify(complaintUpdateService, times(1)).addComplaintUpdate(eq(100L), any(), any(), eq(admin));
        verify(notificationService, never()).createNotification(any(), contains("Assigned"), any(), any());
    }

    @Test
    void assignFacultyToComplaint_StaffInSameDepartment_Success() {
        Complaint complaint = Complaint.builder()
                .id(100L)
                .ticketNumber("CG-202609-1001")
                .student(student)
                .category(academicCategory)
                .department(academicDept)
                .status(Status.ASSIGNED)
                .build();

        ComplaintFacultyAssignRequest request = new ComplaintFacultyAssignRequest(1L, "Assigned by Dean");

        when(complaintRepository.findById(100L)).thenReturn(Optional.of(complaint));
        when(facultyRepository.findById(1L)).thenReturn(Optional.of(activeFaculty));
        when(complaintRepository.save(any(Complaint.class))).thenAnswer(i -> i.getArgument(0));

        ComplaintResponseDto result = complaintService.assignFacultyToComplaint(100L, request, academicStaff);

        assertNotNull(result);
        assertEquals("Dr. Robert Smith", result.getFacultyName());
    }

    @Test
    void assignFacultyToComplaint_StaffOutsideDepartment_ThrowsUnauthorizedException() {
        Complaint complaint = Complaint.builder()
                .id(100L)
                .ticketNumber("CG-202609-1001")
                .student(student)
                .category(academicCategory)
                .department(academicDept)
                .status(Status.ASSIGNED)
                .build();

        ComplaintFacultyAssignRequest request = new ComplaintFacultyAssignRequest(1L, "Hostel staff assigning academic complaint");

        when(complaintRepository.findById(100L)).thenReturn(Optional.of(complaint));

        assertThrows(UnauthorizedException.class, () -> complaintService.assignFacultyToComplaint(100L, request, staff));
    }

    @Test
    void assignFacultyToComplaint_StaffAssigningCrossDepartmentFaculty_ThrowsBusinessRuleViolationException() {
        Faculty hostelFaculty = Faculty.builder()
                .id(5L)
                .facultyId("STF-HST-001")
                .fullName("Warden John")
                .email("warden.john@campus.edu")
                .department(hostelDept)
                .designation("Head Warden")
                .isActive(true)
                .build();

        Complaint complaint = Complaint.builder()
                .id(100L)
                .ticketNumber("CG-202609-1001")
                .student(student)
                .category(academicCategory)
                .department(academicDept)
                .status(Status.ASSIGNED)
                .build();

        ComplaintFacultyAssignRequest request = new ComplaintFacultyAssignRequest(5L, "Assigning hostel warden to academic complaint");

        when(complaintRepository.findById(100L)).thenReturn(Optional.of(complaint));
        when(facultyRepository.findById(5L)).thenReturn(Optional.of(hostelFaculty));

        assertThrows(BusinessRuleViolationException.class, () -> complaintService.assignFacultyToComplaint(100L, request, academicStaff));
    }

    @Test
    void assignFacultyToComplaint_StudentUser_ThrowsUnauthorizedException() {
        ComplaintFacultyAssignRequest request = new ComplaintFacultyAssignRequest(1L, "Student trying to assign");

        assertThrows(UnauthorizedException.class, () -> complaintService.assignFacultyToComplaint(100L, request, student));
    }

    @Test
    void assignFacultyToComplaint_ConflictOfInterest_StaffTargetedFaculty_ThrowsUnauthorizedException() {
        User facultyStaffUser = User.builder()
                .id(40L)
                .fullName("Dr. Robert Smith")
                .email("robert.smith@campus.edu")
                .role(Role.STAFF)
                .department(academicDept)
                .build();

        Complaint complaintFiledAgainstRobert = Complaint.builder()
                .id(200L)
                .student(student)
                .category(academicCategory)
                .department(academicDept)
                .faculty(activeFaculty)
                .subtype("Complaint Against Faculty")
                .build();

        ComplaintFacultyAssignRequest request = new ComplaintFacultyAssignRequest(3L, "Robert trying to reassign complaint against himself");

        when(complaintRepository.findById(200L)).thenReturn(Optional.of(complaintFiledAgainstRobert));

        assertThrows(UnauthorizedException.class, () -> complaintService.assignFacultyToComplaint(200L, request, facultyStaffUser));
    }

    @Test
    void assignFacultyToComplaint_InvalidFacultyId_ThrowsResourceNotFoundException() {
        Complaint complaint = Complaint.builder()
                .id(100L)
                .student(student)
                .category(academicCategory)
                .department(academicDept)
                .build();

        ComplaintFacultyAssignRequest request = new ComplaintFacultyAssignRequest(999L, "Non-existent faculty");

        when(complaintRepository.findById(100L)).thenReturn(Optional.of(complaint));
        when(facultyRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(com.campus.grievance.exception.ResourceNotFoundException.class, () -> complaintService.assignFacultyToComplaint(100L, request, admin));
    }

    @Test
    void assignFacultyToComplaint_InactiveFaculty_ThrowsBusinessRuleViolationException() {
        Complaint complaint = Complaint.builder()
                .id(100L)
                .student(student)
                .category(academicCategory)
                .department(academicDept)
                .build();

        ComplaintFacultyAssignRequest request = new ComplaintFacultyAssignRequest(2L, "Inactive faculty assignment");

        when(complaintRepository.findById(100L)).thenReturn(Optional.of(complaint));
        when(facultyRepository.findById(2L)).thenReturn(Optional.of(inactiveFaculty));

        assertThrows(BusinessRuleViolationException.class, () -> complaintService.assignFacultyToComplaint(100L, request, admin));
    }

    @Test
    void assignFacultyToComplaint_AdminAssignsEligibleOtherStaffUnderOtherGeneralSupport_Success() {
        Department otherSupportDept = Department.builder().id(6L).name("Other / General Support").build();
        ComplaintCategory otherCategory = ComplaintCategory.builder().id(5L).name("OTHER").defaultDepartment(otherSupportDept).build();

        Complaint complaint = Complaint.builder()
                .id(105L)
                .ticketNumber("CG-202610-5001")
                .student(student)
                .category(otherCategory)
                .department(otherSupportDept)
                .status(Status.ASSIGNED)
                .build();

        Faculty otherStaff = Faculty.builder()
                .id(14L)
                .facultyId("OTH-SUP-001")
                .fullName("Rajesh Security")
                .email("rajesh.security@campus.edu")
                .category("Other Staff")
                .designation("Security Guard")
                .department(otherSupportDept)
                .isActive(true)
                .build();

        ComplaintFacultyAssignRequest request = new ComplaintFacultyAssignRequest(14L, "Assigning security guard for gate inspection");

        when(complaintRepository.findById(105L)).thenReturn(Optional.of(complaint));
        when(facultyRepository.findById(14L)).thenReturn(Optional.of(otherStaff));
        when(complaintRepository.save(any(Complaint.class))).thenAnswer(i -> i.getArgument(0));

        ComplaintResponseDto result = complaintService.assignFacultyToComplaint(105L, request, admin);

        assertNotNull(result);
        assertEquals("Rajesh Security", result.getFacultyName());
        assertEquals("OTH-SUP-001", result.getFacultyCode());
        assertEquals("Security Guard", result.getFacultyDesignation());
        assertEquals("Other / General Support", result.getDepartmentName());
        verify(complaintUpdateService, times(1)).addComplaintUpdate(eq(105L), any(), any(), eq(admin));
    }
}
