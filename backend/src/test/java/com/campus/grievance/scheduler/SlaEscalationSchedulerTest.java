package com.campus.grievance.scheduler;

import com.campus.grievance.entity.*;
import com.campus.grievance.repository.ComplaintRepository;
import com.campus.grievance.repository.StatusHistoryRepository;
import com.campus.grievance.repository.UserRepository;
import com.campus.grievance.service.NotificationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class SlaEscalationSchedulerTest {

    @Mock
    private ComplaintRepository complaintRepository;

    @Mock
    private StatusHistoryRepository statusHistoryRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private SLAEscalationScheduler escalationScheduler;

    private User adminUser;
    private Department hostelDept;
    private ComplaintCategory hostelCategory;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        ReflectionTestUtils.setField(escalationScheduler, "defaultSlaDays", 5);

        adminUser = User.builder().id(1L).fullName("System Admin").email("admin@campus.edu").role(Role.ADMIN).build();
        hostelDept = Department.builder().id(1L).name("Hostel Department").build();
        hostelCategory = ComplaintCategory.builder().id(1L).name("HOSTEL").defaultSlaDays(5).defaultDepartment(hostelDept).build();

        when(userRepository.findByRole(Role.ADMIN)).thenReturn(Collections.singletonList(adminUser));
    }

    @Test
    void runSlaEscalationCheck_CreatedOldButEnteredInProgressRecently_NotEscalated() {
        // Created 10 days ago, but entered IN_PROGRESS only 2 days ago
        Complaint complaint = Complaint.builder()
                .id(101L)
                .ticketNumber("CG-202609-1001")
                .category(hostelCategory)
                .department(hostelDept)
                .status(Status.IN_PROGRESS)
                .isEscalated(false)
                .createdAt(LocalDateTime.now().minusDays(10))
                .build();

        StatusHistory inProgressHistory = StatusHistory.builder()
                .id(1L)
                .complaint(complaint)
                .previousStatus(Status.ASSIGNED)
                .newStatus(Status.IN_PROGRESS)
                .createdAt(LocalDateTime.now().minusDays(2)) // Entered IN_PROGRESS 2 days ago
                .build();

        when(complaintRepository.findByStatus(Status.IN_PROGRESS)).thenReturn(Collections.singletonList(complaint));
        when(statusHistoryRepository.findFirstByComplaintIdAndNewStatusOrderByCreatedAtDesc(101L, Status.IN_PROGRESS))
                .thenReturn(Optional.of(inProgressHistory));

        int escalatedCount = escalationScheduler.runSlaEscalationCheck();

        assertEquals(0, escalatedCount);
        assertFalse(complaint.getIsEscalated());
        assertEquals(Status.IN_PROGRESS, complaint.getStatus());
        verify(complaintRepository, never()).save(any(Complaint.class));
    }

    @Test
    void runSlaEscalationCheck_EnteredInProgressBeyondSLA_AutoEscalated() {
        // Entered IN_PROGRESS 6 days ago (SLA is 5)
        Complaint complaint = Complaint.builder()
                .id(102L)
                .ticketNumber("CG-202609-1002")
                .title("Water Leakage")
                .category(hostelCategory)
                .department(hostelDept)
                .status(Status.IN_PROGRESS)
                .isEscalated(false)
                .createdAt(LocalDateTime.now().minusDays(10))
                .build();

        StatusHistory inProgressHistory = StatusHistory.builder()
                .id(2L)
                .complaint(complaint)
                .previousStatus(Status.ASSIGNED)
                .newStatus(Status.IN_PROGRESS)
                .createdAt(LocalDateTime.now().minusDays(6)) // Entered IN_PROGRESS 6 days ago
                .build();

        when(complaintRepository.findByStatus(Status.IN_PROGRESS)).thenReturn(Collections.singletonList(complaint));
        when(statusHistoryRepository.findFirstByComplaintIdAndNewStatusOrderByCreatedAtDesc(102L, Status.IN_PROGRESS))
                .thenReturn(Optional.of(inProgressHistory));

        int escalatedCount = escalationScheduler.runSlaEscalationCheck();

        assertEquals(1, escalatedCount);
        assertTrue(complaint.getIsEscalated());
        assertEquals(Status.ESCALATED, complaint.getStatus());
        assertNotNull(complaint.getEscalatedAt());
        verify(complaintRepository, times(1)).save(complaint);
        verify(statusHistoryRepository, times(1)).save(any(StatusHistory.class));
        verify(notificationService, times(1)).createNotification(eq(adminUser), anyString(), anyString(), eq(102L));
    }

    @Test
    void runSlaEscalationCheck_EnteredInProgressExactlyAtBoundary_AutoEscalated() {
        // Entered IN_PROGRESS exactly 5 days ago (SLA is 5, follows >= rule)
        Complaint complaint = Complaint.builder()
                .id(103L)
                .ticketNumber("CG-202609-1003")
                .title("Fan Noise")
                .category(hostelCategory)
                .department(hostelDept)
                .status(Status.IN_PROGRESS)
                .isEscalated(false)
                .createdAt(LocalDateTime.now().minusDays(7))
                .build();

        StatusHistory inProgressHistory = StatusHistory.builder()
                .id(3L)
                .complaint(complaint)
                .previousStatus(Status.ASSIGNED)
                .newStatus(Status.IN_PROGRESS)
                .createdAt(LocalDateTime.now().minusDays(5)) // Exactly 5 days ago
                .build();

        when(complaintRepository.findByStatus(Status.IN_PROGRESS)).thenReturn(Collections.singletonList(complaint));
        when(statusHistoryRepository.findFirstByComplaintIdAndNewStatusOrderByCreatedAtDesc(103L, Status.IN_PROGRESS))
                .thenReturn(Optional.of(inProgressHistory));

        int escalatedCount = escalationScheduler.runSlaEscalationCheck();

        assertEquals(1, escalatedCount);
        assertTrue(complaint.getIsEscalated());
        assertEquals(Status.ESCALATED, complaint.getStatus());
    }

    @Test
    void runSlaEscalationCheck_RaisedOrAssignedOlderThanSLA_NotEscalated() {
        // RAISED/ASSIGNED status complaints are not queried/eligible for SLA escalation
        when(complaintRepository.findByStatus(Status.IN_PROGRESS)).thenReturn(Collections.emptyList());

        int escalatedCount = escalationScheduler.runSlaEscalationCheck();

        assertEquals(0, escalatedCount);
        verify(complaintRepository, never()).save(any(Complaint.class));
    }

    @Test
    void runSlaEscalationCheck_AlreadyEscalated_Skipped() {
        Complaint alreadyEscalated = Complaint.builder()
                .id(104L)
                .ticketNumber("CG-202609-1004")
                .category(hostelCategory)
                .department(hostelDept)
                .status(Status.IN_PROGRESS)
                .isEscalated(true) // Already escalated
                .build();

        when(complaintRepository.findByStatus(Status.IN_PROGRESS)).thenReturn(Collections.singletonList(alreadyEscalated));

        int escalatedCount = escalationScheduler.runSlaEscalationCheck();

        assertEquals(0, escalatedCount);
        verify(complaintRepository, never()).save(any(Complaint.class));
    }

    @Test
    void runSlaEscalationCheck_ResolvedComplaint_Skipped() {
        // RESOLVED complaints are not returned by findByStatus(Status.IN_PROGRESS)
        when(complaintRepository.findByStatus(Status.IN_PROGRESS)).thenReturn(Collections.emptyList());

        int escalatedCount = escalationScheduler.runSlaEscalationCheck();

        assertEquals(0, escalatedCount);
        verify(complaintRepository, never()).save(any(Complaint.class));
    }
}
