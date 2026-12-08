package com.campus.grievance.exception;

import com.campus.grievance.dto.ApiResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.HttpMediaTypeNotSupportedException;

import static org.junit.jupiter.api.Assertions.*;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler exceptionHandler;

    @BeforeEach
    void setUp() {
        exceptionHandler = new GlobalExceptionHandler();
    }

    @Test
    @DisplayName("HttpMediaTypeNotSupportedException returns HTTP 415 UNSUPPORTED_MEDIA_TYPE with clear error message")
    void handleHttpMediaTypeNotSupported_Returns415() {
        HttpMediaTypeNotSupportedException ex = new HttpMediaTypeNotSupportedException("Content-Type 'text/plain' is not supported");

        ResponseEntity<ApiResponse<Void>> response = exceptionHandler.handleHttpMediaTypeNotSupported(ex);

        assertNotNull(response);
        assertEquals(HttpStatus.UNSUPPORTED_MEDIA_TYPE, response.getStatusCode());
        assertNotNull(response.getBody());
        assertFalse(response.getBody().isSuccess());
        assertTrue(response.getBody().getMessage().contains("Content-Type is not supported"));
        assertTrue(response.getBody().getMessage().contains("text/plain"));
    }
}
