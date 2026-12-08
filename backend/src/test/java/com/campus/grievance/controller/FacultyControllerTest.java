package com.campus.grievance.controller;

import com.campus.grievance.dto.ApiResponse;
import com.campus.grievance.dto.FacultyDto;
import com.campus.grievance.exception.ResourceNotFoundException;
import com.campus.grievance.service.FacultyService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class FacultyControllerTest {

    @Mock
    private FacultyService facultyService;

    private FacultyController facultyController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        facultyController = new FacultyController(facultyService);
    }

    @Test
    @DisplayName("FacultyController.toggleFacultyStatus returns 200 with updated faculty record")
    void toggleFacultyStatus_Success() {
        FacultyDto dto = FacultyDto.builder()
                .id(1L)
                .facultyId("FAC-CS-101")
                .fullName("Dr. Robert Smith")
                .email("robert.smith@campus.edu")
                .isActive(false)
                .build();

        when(facultyService.toggleFacultyStatus(1L, false)).thenReturn(dto);

        ResponseEntity<ApiResponse<FacultyDto>> response = facultyController.toggleFacultyStatus(1L, false);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().isSuccess());
        assertEquals("Staff status updated successfully", response.getBody().getMessage());
        assertFalse(response.getBody().getData().getIsActive());
        verify(facultyService, times(1)).toggleFacultyStatus(1L, false);
    }

    @Test
    @DisplayName("FacultyController.toggleFacultyStatus propagates ResourceNotFoundException when faculty does not exist")
    void toggleFacultyStatus_NotFound() {
        when(facultyService.toggleFacultyStatus(999L, false))
                .thenThrow(new ResourceNotFoundException("Faculty/Staff", "id", 999L));

        assertThrows(ResourceNotFoundException.class, () -> facultyController.toggleFacultyStatus(999L, false));
        verify(facultyService, times(1)).toggleFacultyStatus(999L, false);
    }
}
