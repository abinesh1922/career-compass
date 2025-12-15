package com.careercompass.backend.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Slf4j
@Service
public class FileStorageService {

    private final Path fileStorageLocation;

    public FileStorageService(@Value("${file.upload-dir:uploads/resumes}") String uploadDir) {
        this.fileStorageLocation = Paths.get(uploadDir).toAbsolutePath().normalize();
        
        try {
            Files.createDirectories(this.fileStorageLocation);
            log.info("File storage location initialized: {}", this.fileStorageLocation);
        } catch (IOException ex) {
            throw new RuntimeException("Could not create upload directory!", ex);
        }
    }

    /**
     * Store file and return the file path
     */
    public String storeFile(MultipartFile file, Long userId) {
        // Get original filename
        String originalFilename = StringUtils.cleanPath(file.getOriginalFilename());
        
        try {
            // Validate filename
            if (originalFilename.contains("..")) {
                throw new IllegalArgumentException("Invalid file path: " + originalFilename);
            }

            // Validate file type
            String contentType = file.getContentType();
            if (contentType == null || !isValidFileType(contentType)) {
                throw new IllegalArgumentException("Invalid file type. Only PDF, DOC, and DOCX files are allowed.");
            }

            // Generate unique filename
            String fileExtension = getFileExtension(originalFilename);
            String newFilename = userId + "_" + System.currentTimeMillis() + "_" + UUID.randomUUID().toString().substring(0, 8) + fileExtension;

            // Create user-specific directory
            Path userDirectory = this.fileStorageLocation.resolve(userId.toString());
            Files.createDirectories(userDirectory);

            // Copy file to target location
            Path targetLocation = userDirectory.resolve(newFilename);
            try (InputStream inputStream = file.getInputStream()) {
                Files.copy(inputStream, targetLocation, StandardCopyOption.REPLACE_EXISTING);
            }

            log.info("File stored successfully: {}", targetLocation);
            return targetLocation.toString();

        } catch (IOException ex) {
            log.error("Failed to store file: {}", originalFilename, ex);
            throw new RuntimeException("Failed to store file: " + originalFilename, ex);
        }
    }

    /**
     * Delete file by path
     */
    public void deleteFile(String filePath) {
        if (filePath == null || filePath.isEmpty()) {
            return;
        }

        try {
            Path file = Paths.get(filePath);
            Files.deleteIfExists(file);
            log.info("File deleted successfully: {}", filePath);
        } catch (IOException ex) {
            log.error("Failed to delete file: {}", filePath, ex);
            throw new RuntimeException("Failed to delete file: " + filePath, ex);
        }
    }

    /**
     * Get file path as Path object
     */
    public Path getFilePath(String fileName) {
        return Paths.get(fileName);
    }

    /**
     * Check if file type is valid
     */
    private boolean isValidFileType(String contentType) {
        return contentType.equals("application/pdf") ||
               contentType.equals("application/msword") ||
               contentType.equals("application/vnd.openxmlformats-officedocument.wordprocessingml.document");
    }

    /**
     * Get file extension from filename
     */
    private String getFileExtension(String filename) {
        int lastDotIndex = filename.lastIndexOf('.');
        if (lastDotIndex == -1) {
            return "";
        }
        return filename.substring(lastDotIndex);
    }
}
