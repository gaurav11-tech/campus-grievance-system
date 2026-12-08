package com.campus.grievance.service;

import com.campus.grievance.exception.BusinessRuleViolationException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.*;
import java.util.UUID;

@Service
public class FileStorageService {

    private final Path fileStorageLocation;

    public FileStorageService(@Value("${app.upload.dir:uploads/complaints}") String uploadDir) {
        this.fileStorageLocation = Paths.get(uploadDir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.fileStorageLocation);
        } catch (Exception ex) {
            throw new BusinessRuleViolationException("Could not create the directory where uploaded files will be stored.");
        }
    }

    public String storeFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return null;
        }

        String originalFileName = StringUtils.cleanPath(file.getOriginalFilename() != null ? file.getOriginalFilename() : "file");

        if (originalFileName.contains("..")) {
            throw new BusinessRuleViolationException("Filename contains invalid path sequence: " + originalFileName);
        }

        // Validate max size (5 MB)
        if (file.getSize() > 5 * 1024 * 1024) {
            throw new BusinessRuleViolationException("File size exceeds maximum allowed limit of 5 MB");
        }

        // Validate file extension
        String extension = "";
        int i = originalFileName.lastIndexOf('.');
        if (i > 0) {
            extension = originalFileName.substring(i).toLowerCase();
        }

        if (!extension.equals(".jpg") && !extension.equals(".jpeg") && !extension.equals(".png") && !extension.equals(".webp")
                && !extension.equals(".pdf") && !extension.equals(".doc") && !extension.equals(".docx")) {
            throw new BusinessRuleViolationException("Only image and document files (.jpg, .jpeg, .png, .webp, .pdf, .doc, .docx) are allowed");
        }

        // Generate safe unique filename
        String fileName = UUID.randomUUID().toString() + extension;

        try {
            Path targetLocation = this.fileStorageLocation.resolve(fileName);
            try (InputStream inputStream = file.getInputStream()) {
                Files.copy(inputStream, targetLocation, StandardCopyOption.REPLACE_EXISTING);
            }
            return "/uploads/" + fileName;
        } catch (IOException ex) {
            throw new BusinessRuleViolationException("Could not store file " + fileName + ". Please try again!");
        }
    }

    public void deleteFile(String fileUrl) {
        if (fileUrl == null || fileUrl.trim().isEmpty()) {
            return;
        }
        try {
            String fileName = fileUrl;
            if (fileName.startsWith("/uploads/")) {
                fileName = fileName.substring("/uploads/".length());
            }
            Path targetPath = this.fileStorageLocation.resolve(fileName).normalize();
            if (targetPath.startsWith(this.fileStorageLocation)) {
                Files.deleteIfExists(targetPath);
            }
        } catch (IOException ex) {
            // Log or ignore cleanup errors silently
        }
    }
}
