package com.campus.grievance.service;

import com.campus.grievance.dto.FacultyCreateRequest;
import com.campus.grievance.dto.FacultyDto;
import com.campus.grievance.dto.FacultyUpdateRequest;
import com.campus.grievance.entity.Department;
import com.campus.grievance.entity.Faculty;
import com.campus.grievance.entity.Role;
import com.campus.grievance.entity.User;
import com.campus.grievance.exception.BusinessRuleViolationException;
import com.campus.grievance.exception.ResourceNotFoundException;
import com.campus.grievance.repository.DepartmentRepository;
import com.campus.grievance.repository.FacultyRepository;
import com.campus.grievance.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class FacultyServiceTest {

    @Mock
    private FacultyRepository facultyRepository;

    @Mock
    private DepartmentRepository departmentRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private FacultyService facultyService;

    private Department academicDept;
    private Department hostelDept;
    private Department messDept;
    private Department infraDept;
    private Department otherSupportDept;

    private Faculty activeFaculty;
    private Faculty inactiveFaculty;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        academicDept = Department.builder()
                .id(3L)
                .name("Academic Department")
                .contactEmail("academic@campus.edu")
                .build();

        hostelDept = Department.builder()
                .id(1L)
                .name("Hostel Department")
                .contactEmail("hostel@campus.edu")
                .build();

        messDept = Department.builder()
                .id(2L)
                .name("Mess Department")
                .contactEmail("mess@campus.edu")
                .build();

        infraDept = Department.builder()
                .id(4L)
                .name("Infrastructure Department")
                .contactEmail("infra@campus.edu")
                .build();

        otherSupportDept = Department.builder()
                .id(6L)
                .name("Other / General Support")
                .contactEmail("support@campus.edu")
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

        inactiveFaculty = Faculty.builder()
                .id(2L)
                .facultyId("FAC-ME-301")
                .fullName("Dr. Sarah Connor")
                .email("sarah.connor@campus.edu")
                .department(academicDept)
                .designation("Lecturer")
                .isActive(false)
                .build();
    }

    @Test
    @DisplayName("Auto ID Generation 1: First faculty for a new prefix starts at 001")
    void generateNextFacultyId_FirstFacultyForNewPrefix_StartsAt001() {
        when(departmentRepository.findById(3L)).thenReturn(Optional.of(academicDept));
        when(facultyRepository.findAll()).thenReturn(Collections.emptyList());

        String generatedId = facultyService.generateNextFacultyId("Academic / Faculty", 3L);

        assertEquals("FAC-CS-001", generatedId);
        verify(facultyRepository, never()).save(any(Faculty.class));
    }

    @Test
    @DisplayName("Auto ID Generation 2: Second faculty for same prefix increments to 002")
    void generateNextFacultyId_SecondFacultyForSamePrefix_Generates002() {
        Faculty f1 = Faculty.builder().facultyId("FAC-CS-001").build();
        when(departmentRepository.findById(3L)).thenReturn(Optional.of(academicDept));
        when(facultyRepository.findAll()).thenReturn(List.of(f1));

        String generatedId = facultyService.generateNextFacultyId("Academic / Faculty", 3L);

        assertEquals("FAC-CS-002", generatedId);
    }

    @Test
    @DisplayName("Auto ID Generation 3: Existing FAC-CS-106 generates next FAC-CS-107")
    void generateNextFacultyId_ExistingFACCS106_GeneratesNextFACCS107() {
        Faculty f1 = Faculty.builder().facultyId("FAC-CS-101").build();
        Faculty f2 = Faculty.builder().facultyId("FAC-CS-102").build();
        Faculty f3 = Faculty.builder().facultyId("FAC-CS-106").build();

        when(departmentRepository.findById(3L)).thenReturn(Optional.of(academicDept));
        when(facultyRepository.findAll()).thenReturn(List.of(f1, f2, f3));

        String generatedId = facultyService.generateNextFacultyId("Academic / Faculty", 3L);

        assertEquals("FAC-CS-107", generatedId);
    }

    @Test
    @DisplayName("Auto ID Generation 4: Different prefix maintains its own independent sequence")
    void generateNextFacultyId_DifferentPrefixMaintainsOwnSequence() {
        Faculty f1 = Faculty.builder().facultyId("FAC-CS-106").build();

        when(departmentRepository.findById(1L)).thenReturn(Optional.of(hostelDept));
        when(facultyRepository.findAll()).thenReturn(List.of(f1));

        String hostelGeneratedId = facultyService.generateNextFacultyId("Hostel Staff", 1L);

        assertEquals("HST-BH-001", hostelGeneratedId);
    }

    @Test
    @DisplayName("Auto ID Generation 5: Appropriate category and department prefixes are generated")
    void generateNextFacultyId_AppropriateCategoryAndDepartmentPrefixGenerated() {
        when(facultyRepository.findAll()).thenReturn(Collections.emptyList());

        when(departmentRepository.findById(1L)).thenReturn(Optional.of(hostelDept));
        String hstId = facultyService.generateNextFacultyId("Hostel Staff", 1L);
        assertEquals("HST-BH-001", hstId);

        when(departmentRepository.findById(2L)).thenReturn(Optional.of(messDept));
        String messId = facultyService.generateNextFacultyId("Mess Staff", 2L);
        assertEquals("MSS-MS-001", messId);

        when(departmentRepository.findById(4L)).thenReturn(Optional.of(infraDept));
        String infraId = facultyService.generateNextFacultyId("Infrastructure Staff", 4L);
        assertEquals("INF-IF-001", infraId);
    }

    @Test
    @DisplayName("Registration using current valid preview ID succeeds")
    void createFaculty_MatchingPreviewId_Success() {
        FacultyCreateRequest request = new FacultyCreateRequest();
        request.setFacultyId("FAC-CS-001");
        request.setFullName("Dr. New Faculty");
        request.setEmail("new.faculty@campus.edu");
        request.setDepartmentId(3L);
        request.setDesignation("Assistant Professor");
        request.setCategory("Academic / Faculty");

        when(facultyRepository.existsByEmail("new.faculty@campus.edu")).thenReturn(false);
        when(departmentRepository.findById(3L)).thenReturn(Optional.of(academicDept));
        when(facultyRepository.findAll()).thenReturn(Collections.emptyList());
        when(facultyRepository.save(any(Faculty.class))).thenAnswer(invocation -> {
            Faculty f = invocation.getArgument(0);
            f.setId(10L);
            return f;
        });

        FacultyDto result = facultyService.createFaculty(request);

        assertNotNull(result);
        assertEquals("FAC-CS-001", result.getFacultyId());
        assertEquals("Dr. New Faculty", result.getFullName());
    }

    @Test
    @DisplayName("Registration using manually entered unique valid ID succeeds")
    void createFaculty_ManuallyEnteredUniqueValidId_Success() {
        FacultyCreateRequest request = new FacultyCreateRequest();
        request.setFacultyId("MSS-BH-005"); // Admin changed preview to custom unique ID
        request.setFullName("Dr. Custom ID Staff");
        request.setEmail("custom.staff@campus.edu");
        request.setDepartmentId(3L);
        request.setDesignation("Assistant Professor");
        request.setCategory("Academic / Faculty");

        when(facultyRepository.existsByEmail("custom.staff@campus.edu")).thenReturn(false);
        when(departmentRepository.findById(3L)).thenReturn(Optional.of(academicDept));
        when(facultyRepository.findAll()).thenReturn(Collections.emptyList());
        when(facultyRepository.existsByFacultyId("MSS-BH-005")).thenReturn(false);
        when(facultyRepository.save(any(Faculty.class))).thenAnswer(invocation -> {
            Faculty f = invocation.getArgument(0);
            f.setId(11L);
            return f;
        });

        FacultyDto result = facultyService.createFaculty(request);

        assertNotNull(result);
        assertEquals("MSS-BH-005", result.getFacultyId());
        assertEquals("Dr. Custom ID Staff", result.getFullName());
    }

    @Test
    @DisplayName("Manual ID differing from generated preview succeeds if unique and valid")
    void createFaculty_ManualIdDiffersFromPreview_DoesNotTriggerStalePreviewError() {
        FacultyCreateRequest request = new FacultyCreateRequest();
        request.setFacultyId("FAC-CS-999"); // Different from generated FAC-CS-001
        request.setFullName("Dr. Custom Sequence Staff");
        request.setEmail("custom.seq@campus.edu");
        request.setDepartmentId(3L);
        request.setDesignation("Assistant Professor");
        request.setCategory("Academic / Faculty");

        when(facultyRepository.existsByEmail("custom.seq@campus.edu")).thenReturn(false);
        when(departmentRepository.findById(3L)).thenReturn(Optional.of(academicDept));
        when(facultyRepository.findAll()).thenReturn(Collections.emptyList()); // generateNext returns FAC-CS-001
        when(facultyRepository.existsByFacultyId("FAC-CS-999")).thenReturn(false);
        when(facultyRepository.save(any(Faculty.class))).thenAnswer(invocation -> invocation.getArgument(0));

        FacultyDto result = facultyService.createFaculty(request);

        assertNotNull(result);
        assertEquals("FAC-CS-999", result.getFacultyId());
    }

    @Test
    @DisplayName("Duplicate manually entered ID throws BusinessRuleViolationException")
    void createFaculty_DuplicateManuallyEnteredId_ThrowsBusinessRuleViolation() {
        FacultyCreateRequest request = new FacultyCreateRequest();
        request.setFacultyId("MSS-C1-01"); // Custom ID that already exists
        request.setFullName("Dr. Duplicate Custom ID Staff");
        request.setEmail("dup.custom@campus.edu");
        request.setDepartmentId(3L);
        request.setDesignation("Assistant Professor");
        request.setCategory("Academic / Faculty");

        when(facultyRepository.existsByEmail("dup.custom@campus.edu")).thenReturn(false);
        when(departmentRepository.findById(3L)).thenReturn(Optional.of(academicDept));
        when(facultyRepository.findAll()).thenReturn(Collections.emptyList());
        when(facultyRepository.existsByFacultyId("MSS-C1-01")).thenReturn(true);

        BusinessRuleViolationException exception = assertThrows(
                BusinessRuleViolationException.class,
                () -> facultyService.createFaculty(request)
        );

        assertTrue(exception.getMessage().contains("already in use"));
    }

    @Test
    @DisplayName("Empty manually entered ID throws BusinessRuleViolationException")
    void createFaculty_EmptyManuallyEnteredId_ThrowsBusinessRuleViolation() {
        FacultyCreateRequest request = new FacultyCreateRequest();
        request.setFacultyId("   "); // Empty or whitespace ID
        request.setFullName("Dr. Empty ID Staff");
        request.setEmail("empty.id@campus.edu");
        request.setDepartmentId(3L);
        request.setDesignation("Assistant Professor");
        request.setCategory("Academic / Faculty");

        when(facultyRepository.existsByEmail("empty.id@campus.edu")).thenReturn(false);
        when(departmentRepository.findById(3L)).thenReturn(Optional.of(academicDept));

        BusinessRuleViolationException exception = assertThrows(
                BusinessRuleViolationException.class,
                () -> facultyService.createFaculty(request)
        );

        assertTrue(exception.getMessage().contains("cannot be empty"));
    }

    @Test
    @DisplayName("Stale preview ID is rejected rather than silently replaced")
    void createFaculty_StalePreviewId_ThrowsBusinessRuleViolation() {
        FacultyCreateRequest request = new FacultyCreateRequest();
        request.setFacultyId("FAC-CS-106"); // Stale preview ID provided by client
        request.setFullName("Stale Preview User");
        request.setEmail("stale.user@campus.edu");
        request.setDepartmentId(3L);
        request.setDesignation("Assistant Professor");
        request.setCategory("Academic / Faculty");

        Faculty fExisting = Faculty.builder().facultyId("FAC-CS-106").build();

        when(facultyRepository.existsByEmail("stale.user@campus.edu")).thenReturn(false);
        when(departmentRepository.findById(3L)).thenReturn(Optional.of(academicDept));
        // DB now has FAC-CS-106 so next available expected ID is FAC-CS-107
        when(facultyRepository.findAll()).thenReturn(List.of(fExisting));
        when(facultyRepository.existsByFacultyId("FAC-CS-106")).thenReturn(true);

        BusinessRuleViolationException exception = assertThrows(
                BusinessRuleViolationException.class,
                () -> facultyService.createFaculty(request)
        );

        assertTrue(exception.getMessage().contains("stale or no longer available"));
    }

    @Test
    @DisplayName("Admin create faculty duplicate email throws BusinessRuleViolationException")
    void createFaculty_DuplicateEmail_ThrowsBusinessRuleViolation() {
        FacultyCreateRequest request = new FacultyCreateRequest();
        request.setFullName("Duplicate Email User");
        request.setEmail("robert.smith@campus.edu");
        request.setDepartmentId(3L);
        request.setDesignation("Professor");

        when(facultyRepository.existsByEmail("robert.smith@campus.edu")).thenReturn(true);

        assertThrows(BusinessRuleViolationException.class, () -> facultyService.createFaculty(request));
    }

    @Test
    @DisplayName("Admin update faculty details preserves existing faculty ID without regenerating")
    void updateFaculty_PreservesExistingFacultyId_Success() {
        FacultyUpdateRequest request = new FacultyUpdateRequest();
        request.setFacultyId("FAC-CS-101");
        request.setFullName("Dr. Robert Smith Updated");
        request.setEmail("robert.smith.new@campus.edu");
        request.setDepartmentId(3L);
        request.setDesignation("Senior Professor");
        request.setIsActive(true);

        when(facultyRepository.findById(1L)).thenReturn(Optional.of(activeFaculty));
        when(facultyRepository.existsByFacultyIdAndIdNot("FAC-CS-101", 1L)).thenReturn(false);
        when(facultyRepository.existsByEmailAndIdNot("robert.smith.new@campus.edu", 1L)).thenReturn(false);
        when(departmentRepository.findById(3L)).thenReturn(Optional.of(academicDept));
        when(facultyRepository.save(any(Faculty.class))).thenAnswer(i -> i.getArgument(0));

        FacultyDto result = facultyService.updateFaculty(1L, request);

        assertEquals("FAC-CS-101", result.getFacultyId());
        assertEquals("Dr. Robert Smith Updated", result.getFullName());
        assertEquals("Senior Professor", result.getDesignation());
    }

    @Test
    @DisplayName("Toggle faculty status: Deactivating faculty without matching user succeeds and updates faculty is_active only")
    void toggleFacultyStatus_WithoutMatchingUser_DeactivatesFacultySuccessfully() {
        when(facultyRepository.findById(1L)).thenReturn(Optional.of(activeFaculty));
        when(facultyRepository.save(any(Faculty.class))).thenAnswer(i -> i.getArgument(0));
        when(userRepository.findAllByEmailIgnoreCase("robert.smith@campus.edu")).thenReturn(Collections.emptyList());

        FacultyDto result = facultyService.toggleFacultyStatus(1L, false);

        assertNotNull(result);
        assertFalse(result.getIsActive());
        verify(facultyRepository, times(1)).save(activeFaculty);
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Toggle faculty status: Deactivating faculty synchronizes matching User account to inactive")
    void toggleFacultyStatus_WithMatchingUser_DeactivatesBothFacultyAndUser() {
        User matchingStaffUser = User.builder()
                .id(20L)
                .fullName("Dr. Robert Smith")
                .email("robert.smith@campus.edu")
                .role(Role.STAFF)
                .isActive(true)
                .build();

        when(facultyRepository.findById(1L)).thenReturn(Optional.of(activeFaculty));
        when(facultyRepository.save(any(Faculty.class))).thenAnswer(i -> i.getArgument(0));
        when(userRepository.findAllByEmailIgnoreCase("robert.smith@campus.edu"))
                .thenReturn(List.of(matchingStaffUser));
        when(userRepository.save(any(User.class))).thenAnswer(i -> i.getArgument(0));

        FacultyDto result = facultyService.toggleFacultyStatus(1L, false);

        assertNotNull(result);
        assertFalse(result.getIsActive());
        assertFalse(matchingStaffUser.getIsActive());
        verify(facultyRepository, times(1)).save(activeFaculty);
        verify(userRepository, times(1)).save(matchingStaffUser);
    }

    @Test
    @DisplayName("Toggle faculty status: Activating faculty synchronizes matching User account to active")
    void toggleFacultyStatus_WithMatchingUser_ActivatesBothFacultyAndUser() {
        User matchingStaffUser = User.builder()
                .id(21L)
                .fullName("Dr. Sarah Connor")
                .email("sarah.connor@campus.edu")
                .role(Role.STAFF)
                .isActive(false)
                .build();

        when(facultyRepository.findById(2L)).thenReturn(Optional.of(inactiveFaculty));
        when(facultyRepository.save(any(Faculty.class))).thenAnswer(i -> i.getArgument(0));
        when(userRepository.findAllByEmailIgnoreCase("sarah.connor@campus.edu"))
                .thenReturn(List.of(matchingStaffUser));
        when(userRepository.save(any(User.class))).thenAnswer(i -> i.getArgument(0));

        FacultyDto result = facultyService.toggleFacultyStatus(2L, true);

        assertNotNull(result);
        assertTrue(result.getIsActive());
        assertTrue(matchingStaffUser.getIsActive());
        verify(facultyRepository, times(1)).save(inactiveFaculty);
        verify(userRepository, times(1)).save(matchingStaffUser);
    }

    @Test
    @DisplayName("Toggle faculty status: Missing faculty ID throws ResourceNotFoundException")
    void toggleFacultyStatus_MissingFacultyId_ThrowsResourceNotFoundException() {
        when(facultyRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> facultyService.toggleFacultyStatus(999L, false));
        verify(facultyRepository, never()).save(any(Faculty.class));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Toggle faculty status: Null isActive throws BusinessRuleViolationException")
    void toggleFacultyStatus_NullIsActive_ThrowsBusinessRuleViolationException() {
        assertThrows(BusinessRuleViolationException.class, () -> facultyService.toggleFacultyStatus(1L, null));
        verify(facultyRepository, never()).findById(any());
    }

    @Test
    @DisplayName("Toggle faculty status: Ambiguous multiple user matches skips user modification safely")
    void toggleFacultyStatus_AmbiguousMultipleUserMatches_SkipsUserModification() {
        User user1 = User.builder().id(101L).email("robert.smith@campus.edu").role(Role.STAFF).isActive(true).build();
        User user2 = User.builder().id(102L).email("robert.smith@campus.edu").role(Role.STAFF).isActive(true).build();

        when(facultyRepository.findById(1L)).thenReturn(Optional.of(activeFaculty));
        when(facultyRepository.save(any(Faculty.class))).thenAnswer(i -> i.getArgument(0));
        when(userRepository.findAllByEmailIgnoreCase("robert.smith@campus.edu")).thenReturn(List.of(user1, user2));

        FacultyDto result = facultyService.toggleFacultyStatus(1L, false);

        assertNotNull(result);
        assertFalse(result.getIsActive());
        // Verify neither ambiguous user was modified or saved
        assertTrue(user1.getIsActive());
        assertTrue(user2.getIsActive());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Toggle faculty status: Blank or null email on faculty updates faculty without user lookup")
    void toggleFacultyStatus_BlankEmail_UpdatesFacultyWithoutUserLookup() {
        Faculty facultyNoEmail = Faculty.builder()
                .id(5L)
                .facultyId("FAC-NO-EMAIL")
                .fullName("No Email Staff")
                .email("   ")
                .isActive(true)
                .build();

        when(facultyRepository.findById(5L)).thenReturn(Optional.of(facultyNoEmail));
        when(facultyRepository.save(any(Faculty.class))).thenAnswer(i -> i.getArgument(0));

        FacultyDto result = facultyService.toggleFacultyStatus(5L, false);

        assertNotNull(result);
        assertFalse(result.getIsActive());
        verify(userRepository, never()).findAllByEmailIgnoreCase(any());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Toggle faculty status: Database exception during user save propagates for transactional rollback")
    void toggleFacultyStatus_DatabaseErrorOnUserSave_ThrowsException() {
        User matchingStaffUser = User.builder()
                .id(20L)
                .fullName("Dr. Robert Smith")
                .email("robert.smith@campus.edu")
                .role(Role.STAFF)
                .isActive(true)
                .build();

        when(facultyRepository.findById(1L)).thenReturn(Optional.of(activeFaculty));
        when(facultyRepository.save(any(Faculty.class))).thenAnswer(i -> i.getArgument(0));
        when(userRepository.findAllByEmailIgnoreCase("robert.smith@campus.edu"))
                .thenReturn(List.of(matchingStaffUser));
        when(userRepository.save(any(User.class))).thenThrow(new RuntimeException("Database connection dropped"));

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> facultyService.toggleFacultyStatus(1L, false));

        assertEquals("Database connection dropped", exception.getMessage());
    }

    @Test
    @DisplayName("Get active faculty returns only active records")
    void getActiveFaculty_ReturnsActiveOnly() {
        when(facultyRepository.findByIsActiveTrue()).thenReturn(List.of(activeFaculty));

        List<FacultyDto> list = facultyService.getActiveFaculty(null);

        assertEquals(1, list.size());
        assertEquals("FAC-CS-101", list.get(0).getFacultyId());
    }

    @Test
    @DisplayName("Other Staff: Register with predefined designation succeeds")
    void createFaculty_OtherStaffPredefinedDesignation_Success() {
        FacultyCreateRequest request = new FacultyCreateRequest();
        request.setFullName("Ramesh Kumar");
        request.setEmail("ramesh.guard@campus.edu");
        request.setCategory("Other Staff");
        request.setDepartmentId(6L);
        request.setDesignation("Security Guard");
        request.setAssignedArea("Main Gate");

        when(facultyRepository.existsByEmail("ramesh.guard@campus.edu")).thenReturn(false);
        when(departmentRepository.findById(6L)).thenReturn(Optional.of(otherSupportDept));
        when(facultyRepository.findAll()).thenReturn(Collections.emptyList());
        when(facultyRepository.save(any(Faculty.class))).thenAnswer(i -> {
            Faculty f = i.getArgument(0);
            f.setId(20L);
            return f;
        });

        FacultyDto result = facultyService.createFaculty(request);

        assertNotNull(result);
        assertEquals("Security Guard", result.getDesignation());
        assertEquals("Other Staff", result.getCategory());
        assertEquals("Other / General Support", result.getDepartmentName());
        assertEquals("OTH-SUP-001", result.getFacultyId());
    }

    @Test
    @DisplayName("Other Staff: Register with custom designation succeeds without restricting to predefined list")
    void createFaculty_OtherStaffCustomDesignation_Success() {
        FacultyCreateRequest request = new FacultyCreateRequest();
        request.setFullName("Suresh Driver");
        request.setEmail("suresh.driver@campus.edu");
        request.setCategory("Other Staff");
        request.setDepartmentId(6L);
        request.setDesignation("  Campus Ambulance Driver  "); // Test whitespace trimming

        when(facultyRepository.existsByEmail("suresh.driver@campus.edu")).thenReturn(false);
        when(departmentRepository.findById(6L)).thenReturn(Optional.of(otherSupportDept));
        when(facultyRepository.findAll()).thenReturn(Collections.emptyList());
        when(facultyRepository.save(any(Faculty.class))).thenAnswer(i -> {
            Faculty f = i.getArgument(0);
            f.setId(21L);
            return f;
        });

        FacultyDto result = facultyService.createFaculty(request);

        assertNotNull(result);
        assertEquals("Campus Ambulance Driver", result.getDesignation());
        assertEquals("Other / General Support", result.getDepartmentName());
    }

    @Test
    @DisplayName("Other Staff: Reject blank or whitespace-only designation on registration")
    void createFaculty_BlankDesignation_ThrowsBusinessRuleViolationException() {
        FacultyCreateRequest request = new FacultyCreateRequest();
        request.setFullName("Blank Desig Staff");
        request.setEmail("blank.desig@campus.edu");
        request.setCategory("Other Staff");
        request.setDepartmentId(6L);
        request.setDesignation("   ");

        when(facultyRepository.existsByEmail("blank.desig@campus.edu")).thenReturn(false);

        BusinessRuleViolationException ex = assertThrows(BusinessRuleViolationException.class,
                () -> facultyService.createFaculty(request));
        assertTrue(ex.getMessage().contains("Designation/Role is required and cannot be blank"));
        verify(facultyRepository, never()).save(any(Faculty.class));
    }

    @Test
    @DisplayName("Other Staff: Reject blank or whitespace-only designation on edit")
    void updateFaculty_BlankDesignation_ThrowsBusinessRuleViolationException() {
        Faculty existing = Faculty.builder()
                .id(25L)
                .facultyId("OTH-SUP-005")
                .fullName("Existing Staff")
                .email("existing@campus.edu")
                .category("Other Staff")
                .department(otherSupportDept)
                .designation("Security Guard")
                .isActive(true)
                .build();

        FacultyUpdateRequest request = new FacultyUpdateRequest();
        request.setFullName("Existing Staff");
        request.setEmail("existing@campus.edu");
        request.setCategory("Other Staff");
        request.setDepartmentId(6L);
        request.setDesignation("   ");
        request.setIsActive(true);

        when(facultyRepository.findById(25L)).thenReturn(Optional.of(existing));

        BusinessRuleViolationException ex = assertThrows(BusinessRuleViolationException.class,
                () -> facultyService.updateFaculty(25L, request));
        assertTrue(ex.getMessage().contains("Designation/Role is required and cannot be blank"));
        verify(facultyRepository, never()).save(any(Faculty.class));
    }

    @Test
    @DisplayName("Other Staff: Save and retrieve Other / General Support correctly")
    void saveAndRetrieve_OtherGeneralSupport_Correctly() {
        Faculty saved = Faculty.builder()
                .id(30L)
                .facultyId("OTH-SUP-002")
                .fullName("Pooja Housekeeping")
                .email("pooja.hk@campus.edu")
                .category("Other Staff")
                .designation("Housekeeping Staff")
                .department(otherSupportDept)
                .isActive(true)
                .build();

        when(facultyRepository.findById(30L)).thenReturn(Optional.of(saved));

        FacultyDto dto = facultyService.getFacultyById(30L);

        assertNotNull(dto);
        assertEquals("Other / General Support", dto.getDepartmentName());
        assertEquals(6L, dto.getDepartmentId());
        assertEquals("Housekeeping Staff", dto.getDesignation());
    }

    @Test
    @DisplayName("Other Staff: Editing staff record preserves custom designation and department")
    void updateFaculty_PreservesCustomDesignationAndDepartment() {
        Faculty existing = Faculty.builder()
                .id(35L)
                .facultyId("OTH-SUP-003")
                .fullName("Karan Plumber")
                .email("karan.plumber@campus.edu")
                .category("Other Staff")
                .designation("Senior Hydraulic Plumber")
                .department(otherSupportDept)
                .isActive(true)
                .build();

        FacultyUpdateRequest request = new FacultyUpdateRequest();
        request.setFullName("Karan Plumber Updated");
        request.setEmail("karan.plumber@campus.edu");
        request.setCategory("Other Staff");
        request.setDepartmentId(6L);
        request.setDesignation("Master Plumbing Specialist");
        request.setIsActive(true);

        when(facultyRepository.findById(35L)).thenReturn(Optional.of(existing));
        when(departmentRepository.findById(6L)).thenReturn(Optional.of(otherSupportDept));
        when(facultyRepository.save(any(Faculty.class))).thenAnswer(i -> i.getArgument(0));

        FacultyDto updated = facultyService.updateFaculty(35L, request);

        assertNotNull(updated);
        assertEquals("Master Plumbing Specialist", updated.getDesignation());
        assertEquals("Other / General Support", updated.getDepartmentName());
        assertEquals(6L, updated.getDepartmentId());
        assertEquals("OTH-SUP-003", updated.getFacultyId());
    }

    @Test
    @DisplayName("Other Staff Categories: Retain existing registration and ID behavior")
    void createFaculty_AcademicFacultyCategory_RetainsExistingBehavior() {
        FacultyCreateRequest request = new FacultyCreateRequest();
        request.setFullName("Dr. Alan Turing");
        request.setEmail("alan.turing@campus.edu");
        request.setCategory("Academic / Faculty");
        request.setDepartmentId(3L);
        request.setDesignation("Professor");

        when(facultyRepository.existsByEmail("alan.turing@campus.edu")).thenReturn(false);
        when(departmentRepository.findById(3L)).thenReturn(Optional.of(academicDept));
        when(facultyRepository.findAll()).thenReturn(Collections.emptyList());
        when(facultyRepository.save(any(Faculty.class))).thenAnswer(i -> i.getArgument(0));

        FacultyDto result = facultyService.createFaculty(request);

        assertNotNull(result);
        assertEquals("FAC-CS-001", result.getFacultyId());
        assertEquals("Professor", result.getDesignation());
        assertEquals("Academic Department", result.getDepartmentName());
    }

    @Test
    @DisplayName("Prefix generation: Other Staff under Other / General Support generates OTH-SUP prefix")
    void generateNextFacultyId_OtherStaffOtherSupport_GeneratesOTHSUPPrefix() {
        when(departmentRepository.findById(6L)).thenReturn(Optional.of(otherSupportDept));
        when(facultyRepository.findAll()).thenReturn(Collections.emptyList());

        String generatedId = facultyService.generateNextFacultyId("Other Staff", 6L);

        assertEquals("OTH-SUP-001", generatedId);
    }
}
