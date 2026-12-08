package com.campus.grievance.service;

import com.campus.grievance.exception.BusinessRuleViolationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import static org.junit.jupiter.api.Assertions.*;

class FileStorageServiceTest {

    private FileStorageService fileStorageService;

    @BeforeEach
    void setUp() {
        fileStorageService = new FileStorageService("target/test-uploads");
    }

    @Test
    @DisplayName("File Storage Audit: Null or empty file returns null safely")
    void storeFile_NullOrEmpty_ReturnsNull() {
        assertNull(fileStorageService.storeFile(null));

        MockMultipartFile emptyFile = new MockMultipartFile("photo", "", "image/jpeg", new byte[0]);
        assertNull(fileStorageService.storeFile(emptyFile));
    }

    @Test
    @DisplayName("File Storage Audit: Valid JPG image returns safe /uploads/ UUID path")
    void storeFile_ValidImage_ReturnsUploadPath() {
        MockMultipartFile validFile = new MockMultipartFile("photo", "my_photo.jpg", "image/jpeg", "fake image content".getBytes());

        String path = fileStorageService.storeFile(validFile);

        assertNotNull(path);
        assertTrue(path.startsWith("/uploads/"));
        assertTrue(path.endsWith(".jpg"));
        assertFalse(path.contains("my_photo")); // Verifies random UUID renaming
    }

    @Test
    @DisplayName("File Storage Audit: File size exceeding 5MB throws BusinessRuleViolationException")
    void storeFile_OversizedFile_ThrowsException() {
        byte[] largeBytes = new byte[5 * 1024 * 1024 + 1]; // 5MB + 1 byte
        MockMultipartFile oversizedFile = new MockMultipartFile("photo", "large.png", "image/png", largeBytes);

        BusinessRuleViolationException ex = assertThrows(BusinessRuleViolationException.class, () -> {
            fileStorageService.storeFile(oversizedFile);
        });

        assertTrue(ex.getMessage().contains("exceeds maximum allowed limit of 5 MB"));
    }

    @Test
    @DisplayName("File Storage Audit: Executable file extensions (.exe, .php, .jsp) throw BusinessRuleViolationException")
    void storeFile_ExecutableExtension_ThrowsException() {
        MockMultipartFile exeFile = new MockMultipartFile("photo", "malicious.exe", "application/octet-stream", "bad binary".getBytes());
        MockMultipartFile phpFile = new MockMultipartFile("photo", "shell.php", "application/x-php", "<?php echo 'hack'; ?>".getBytes());
        MockMultipartFile jspFile = new MockMultipartFile("photo", "webshell.jsp", "text/html", "<% out.print(\"hack\"); %>".getBytes());

        assertThrows(BusinessRuleViolationException.class, () -> fileStorageService.storeFile(exeFile));
        assertThrows(BusinessRuleViolationException.class, () -> fileStorageService.storeFile(phpFile));
        assertThrows(BusinessRuleViolationException.class, () -> fileStorageService.storeFile(jspFile));
    }

    @Test
    @DisplayName("File Storage Audit: Path traversal sequence in filename throws BusinessRuleViolationException")
    void storeFile_PathTraversalInFilename_ThrowsException() {
        MockMultipartFile traversalFile1 = new MockMultipartFile("photo", "../../etc/passwd.jpg", "image/jpeg", "content".getBytes());
        MockMultipartFile traversalFile2 = new MockMultipartFile("photo", "..\\..\\windows\\system32.png", "image/png", "content".getBytes());

        assertThrows(BusinessRuleViolationException.class, () -> fileStorageService.storeFile(traversalFile1));
        assertThrows(BusinessRuleViolationException.class, () -> fileStorageService.storeFile(traversalFile2));
    }
}
