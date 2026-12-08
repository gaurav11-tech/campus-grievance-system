package com.campus.grievance.service;

import com.campus.grievance.entity.ComplaintCategory;
import com.campus.grievance.entity.Department;
import com.campus.grievance.exception.BusinessRuleViolationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ComplaintRoutingServiceTest {

    private ComplaintRoutingService routingService;

    @BeforeEach
    void setUp() {
        routingService = new ComplaintRoutingService();
    }

    @Test
    void routeHostelCategory_ToHostelDepartment() {
        Department hostelDept = Department.builder().id(1L).name("Hostel Department").build();
        ComplaintCategory hostelCategory = ComplaintCategory.builder()
                .id(1L)
                .name("HOSTEL")
                .defaultDepartment(hostelDept)
                .build();

        Department target = routingService.determineTargetDepartment(hostelCategory);
        assertEquals(hostelDept, target);
        assertEquals("Hostel Department", target.getName());
    }

    @Test
    void routeMessCategory_ToMessDepartment() {
        Department messDept = Department.builder().id(2L).name("Mess Department").build();
        ComplaintCategory messCategory = ComplaintCategory.builder()
                .id(2L)
                .name("MESS")
                .defaultDepartment(messDept)
                .build();

        Department target = routingService.determineTargetDepartment(messCategory);
        assertEquals(messDept, target);
    }

    @Test
    void routeAcademicCategory_ToAcademicDepartment() {
        Department academicDept = Department.builder().id(3L).name("Academic Department").build();
        ComplaintCategory academicCategory = ComplaintCategory.builder()
                .id(3L)
                .name("ACADEMIC")
                .defaultDepartment(academicDept)
                .build();

        Department target = routingService.determineTargetDepartment(academicCategory);
        assertEquals(academicDept, target);
    }

    @Test
    void routeInfrastructureCategory_ToInfrastructureDepartment() {
        Department infraDept = Department.builder().id(4L).name("Infrastructure Department").build();
        ComplaintCategory infraCategory = ComplaintCategory.builder()
                .id(4L)
                .name("INFRASTRUCTURE")
                .defaultDepartment(infraDept)
                .build();

        Department target = routingService.determineTargetDepartment(infraCategory);
        assertEquals(infraDept, target);
    }

    @Test
    void routeOtherCategory_ToOtherDepartment() {
        Department generalDept = Department.builder().id(5L).name("General Administration").build();
        ComplaintCategory otherCategory = ComplaintCategory.builder()
                .id(5L)
                .name("OTHER")
                .defaultDepartment(generalDept)
                .build();

        Department target = routingService.determineTargetDepartment(otherCategory);
        assertEquals(generalDept, target);
    }

    @Test
    void routeCategory_MissingDefaultDepartment_ThrowsException() {
        ComplaintCategory unmappedCategory = ComplaintCategory.builder()
                .id(99L)
                .name("UNMAPPED")
                .defaultDepartment(null)
                .build();

        assertThrows(BusinessRuleViolationException.class, () -> routingService.determineTargetDepartment(unmappedCategory));
    }

    @Test
    void routeCategory_NullCategory_ThrowsException() {
        assertThrows(BusinessRuleViolationException.class, () -> routingService.determineTargetDepartment(null));
    }
}
