package com.campus.grievance.service;

import com.campus.grievance.dto.AdminAnalyticsSummaryResponse;
import com.campus.grievance.entity.*;
import com.campus.grievance.repository.ComplaintRepository;
import com.campus.grievance.repository.FeedbackRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

class AdminAnalyticsServiceTest {

    @Mock
    private ComplaintRepository complaintRepository;

    @Mock
    private FeedbackRepository feedbackRepository;

    @InjectMocks
    private AdminAnalyticsService analyticsService;

    private Department hostelDept;
    private Department messDept;
    private ComplaintCategory hostelCategory;
    private ComplaintCategory messCategory;
    private User student;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        hostelDept = Department.builder().id(1L).name("Hostel Department").build();
        messDept = Department.builder().id(2L).name("Mess Department").build();

        hostelCategory = ComplaintCategory.builder().id(1L).name("HOSTEL").defaultDepartment(hostelDept).build();
        messCategory = ComplaintCategory.builder().id(2L).name("MESS").defaultDepartment(messDept).build();

        student = User.builder().id(10L).fullName("Test Student").role(Role.STUDENT).build();
    }

    @Test
    void getAnalyticsSummary_EmptyDatabase_ReturnsSafeZeroes() {
        when(complaintRepository.findAll()).thenReturn(Collections.emptyList());
        when(feedbackRepository.getAverageRating()).thenReturn(null);

        AdminAnalyticsSummaryResponse summary = analyticsService.getAnalyticsSummary(null, null);

        assertNotNull(summary);
        assertEquals(0L, summary.getTotalComplaints());
        assertEquals(0L, summary.getResolvedCount());
        assertEquals(0.0, summary.getAverageResolutionTimeHours());
        assertEquals(0.0, summary.getAverageFeedbackRating());
        assertEquals(0.0, summary.getResolutionRatePercentage());
        assertTrue(summary.getComplaintsByCategory().isEmpty());
        assertTrue(summary.getEscalationsByDepartment().isEmpty());
    }

    @Test
    void getAnalyticsSummary_WithResolvedAndEscalatedData_CalculatesMetricsCorrectly() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime createdTime = now.minusHours(48); // 48 hours ago
        LocalDateTime resolvedTime = now; // 48 hours resolution time

        Complaint c1 = Complaint.builder()
                .id(1L)
                .ticketNumber("CG-1001")
                .student(student)
                .category(hostelCategory)
                .department(hostelDept)
                .status(Status.RESOLVED)
                .createdAt(createdTime)
                .resolvedAt(resolvedTime)
                .build();

        Complaint c2 = Complaint.builder()
                .id(2L)
                .ticketNumber("CG-1002")
                .student(student)
                .category(messCategory)
                .department(messDept)
                .status(Status.ESCALATED)
                .isEscalated(true)
                .createdAt(now.minusDays(6))
                .build();

        when(complaintRepository.findAll()).thenReturn(Arrays.asList(c1, c2));
        when(feedbackRepository.getAverageRating()).thenReturn(4.5);

        AdminAnalyticsSummaryResponse summary = analyticsService.getAnalyticsSummary(null, null);

        assertNotNull(summary);
        assertEquals(2L, summary.getTotalComplaints());
        assertEquals(1L, summary.getResolvedCount());
        assertEquals(1L, summary.getEscalatedCount());
        assertEquals(50.0, summary.getResolutionRatePercentage()); // 1 out of 2 = 50%
        assertEquals(48.0, summary.getAverageResolutionTimeHours());
        assertEquals(4.5, summary.getAverageFeedbackRating());
        assertEquals(2, summary.getComplaintsByCategory().size());
        assertEquals(1, summary.getEscalationsByDepartment().size());
        assertEquals("Mess Department", summary.getEscalationsByDepartment().get(0).getDepartment());
    }

    @Test
    void getAnalyticsSummary_CalculatesReopenedAndUnassignedCountCorrectly() {
        Faculty faculty = Faculty.builder().id(1L).fullName("Dr. Smith").department(hostelDept).build();

        Complaint c1 = Complaint.builder()
                .id(1L)
                .ticketNumber("CG-1001")
                .student(student)
                .category(hostelCategory)
                .department(hostelDept)
                .status(Status.REOPEN_REQUESTED)
                .faculty(null) // Unassigned
                .createdAt(LocalDateTime.now())
                .build();

        Complaint c2 = Complaint.builder()
                .id(2L)
                .ticketNumber("CG-1002")
                .student(student)
                .category(messCategory)
                .department(messDept)
                .status(Status.REOPENED)
                .faculty(faculty) // Assigned
                .createdAt(LocalDateTime.now())
                .build();

        Complaint c3 = Complaint.builder()
                .id(3L)
                .ticketNumber("CG-1003")
                .student(student)
                .category(hostelCategory)
                .department(hostelDept)
                .status(Status.IN_PROGRESS)
                .faculty(null) // Unassigned
                .createdAt(LocalDateTime.now())
                .build();

        when(complaintRepository.findAll()).thenReturn(Arrays.asList(c1, c2, c3));

        AdminAnalyticsSummaryResponse summary = analyticsService.getAnalyticsSummary(null, null);

        assertNotNull(summary);
        assertEquals(3L, summary.getTotalComplaints());
        assertEquals(2L, summary.getReopenedCount()); // c1 (REOPEN_REQUESTED) + c2 (REOPENED)
        assertEquals(2L, summary.getUnassignedCount()); // c1 (null) + c3 (null)
    }

    @Test
    void getAnalyticsSummary_DateFilteringAppliesToReopenedAndUnassignedMetrics() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime pastDate = now.minusDays(10);

        Complaint oldReopenedUnassigned = Complaint.builder()
                .id(1L)
                .ticketNumber("CG-1001")
                .student(student)
                .category(hostelCategory)
                .department(hostelDept)
                .status(Status.REOPENED)
                .faculty(null)
                .createdAt(pastDate)
                .build();

        Complaint recentReopenedUnassigned = Complaint.builder()
                .id(2L)
                .ticketNumber("CG-1002")
                .student(student)
                .category(messCategory)
                .department(messDept)
                .status(Status.REOPENED)
                .faculty(null)
                .createdAt(now.minusDays(1))
                .build();

        when(complaintRepository.findAll()).thenReturn(Arrays.asList(oldReopenedUnassigned, recentReopenedUnassigned));

        // Filter from 5 days ago to now (should exclude oldReopenedUnassigned)
        AdminAnalyticsSummaryResponse filteredSummary = analyticsService.getAnalyticsSummary(now.minusDays(5), now);

        assertNotNull(filteredSummary);
        assertEquals(1L, filteredSummary.getTotalComplaints());
        assertEquals(1L, filteredSummary.getReopenedCount());
        assertEquals(1L, filteredSummary.getUnassignedCount());
    }

    @Test
    void getAnalyticsSummary_CalculatesFacultyWorkloadAndSortsCorrectly() {
        LocalDateTime now = LocalDateTime.now();

        Faculty f1 = Faculty.builder().id(101L).facultyId("FAC-101").fullName("Dr. Bob Smith").department(hostelDept).build();
        Faculty f2 = Faculty.builder().id(102L).facultyId("FAC-102").fullName("Dr. Alice Walker").department(messDept).build();

        // Faculty 1: 3 complaints (1 CONFIRMED_RESOLVED, 1 RESOLVED, 1 REOPENED) -> total=3, resolved=2, pending=1
        Complaint c1 = Complaint.builder().id(1L).ticketNumber("CG-1").student(student).category(hostelCategory).department(hostelDept).faculty(f1).status(Status.CONFIRMED_RESOLVED).createdAt(now).build();
        Complaint c2 = Complaint.builder().id(2L).ticketNumber("CG-2").student(student).category(hostelCategory).department(hostelDept).faculty(f1).status(Status.RESOLVED).createdAt(now).build();
        Complaint c3 = Complaint.builder().id(3L).ticketNumber("CG-3").student(student).category(hostelCategory).department(hostelDept).faculty(f1).status(Status.REOPENED).createdAt(now).build();

        // Faculty 2: 1 complaint (IN_PROGRESS) -> total=1, resolved=0, pending=1
        Complaint c4 = Complaint.builder().id(4L).ticketNumber("CG-4").student(student).category(messCategory).department(messDept).faculty(f2).status(Status.IN_PROGRESS).createdAt(now).build();

        // Unassigned complaint -> should be excluded from facultyWorkload
        Complaint c5 = Complaint.builder().id(5L).ticketNumber("CG-5").student(student).category(hostelCategory).department(hostelDept).faculty(null).status(Status.RAISED).createdAt(now).build();

        when(complaintRepository.findAll()).thenReturn(Arrays.asList(c1, c2, c3, c4, c5));

        AdminAnalyticsSummaryResponse summary = analyticsService.getAnalyticsSummary(null, null);

        assertNotNull(summary);
        assertEquals(2, summary.getFacultyWorkload().size());

        // First item should be Dr. Bob Smith (3 assigned)
        var w1 = summary.getFacultyWorkload().get(0);
        assertEquals("FAC-101", w1.getFacultyCode());
        assertEquals("Dr. Bob Smith", w1.getFacultyName());
        assertEquals("Hostel Department", w1.getDepartmentName());
        assertEquals(3L, w1.getTotalAssigned());
        assertEquals(2L, w1.getResolvedCount());
        assertEquals(1L, w1.getPendingCount());

        // Second item should be Dr. Alice Walker (1 assigned)
        var w2 = summary.getFacultyWorkload().get(1);
        assertEquals("FAC-102", w2.getFacultyCode());
        assertEquals("Dr. Alice Walker", w2.getFacultyName());
        assertEquals("Mess Department", w2.getDepartmentName());
        assertEquals(1L, w2.getTotalAssigned());
        assertEquals(0L, w2.getResolvedCount());
        assertEquals(1L, w2.getPendingCount());
    }

    @Test
    void getAnalyticsSummary_FacultyWorkloadDateFilteringApplies() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime oldDate = now.minusDays(20);

        Faculty f1 = Faculty.builder().id(101L).facultyId("FAC-101").fullName("Dr. Bob").department(hostelDept).build();

        Complaint oldComplaint = Complaint.builder().id(1L).ticketNumber("CG-1").student(student).category(hostelCategory).department(hostelDept).faculty(f1).status(Status.IN_PROGRESS).createdAt(oldDate).build();
        Complaint recentComplaint = Complaint.builder().id(2L).ticketNumber("CG-2").student(student).category(hostelCategory).department(hostelDept).faculty(f1).status(Status.RESOLVED).createdAt(now.minusDays(1)).build();

        when(complaintRepository.findAll()).thenReturn(Arrays.asList(oldComplaint, recentComplaint));

        // Filter last 5 days
        AdminAnalyticsSummaryResponse summary = analyticsService.getAnalyticsSummary(now.minusDays(5), now);

        assertNotNull(summary);
        assertEquals(1, summary.getFacultyWorkload().size());
        assertEquals(1L, summary.getFacultyWorkload().get(0).getTotalAssigned());
        assertEquals(1L, summary.getFacultyWorkload().get(0).getResolvedCount());
        assertEquals(0L, summary.getFacultyWorkload().get(0).getPendingCount());
    }
}
