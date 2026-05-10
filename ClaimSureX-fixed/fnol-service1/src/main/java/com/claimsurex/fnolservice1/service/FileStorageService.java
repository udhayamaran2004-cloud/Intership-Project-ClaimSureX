package com.claimsurex.fnolservice1.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.*;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
public class FileStorageService {

    private static final List<String> ALLOWED_CONTENT_TYPES = List.of(
            "application/pdf",
            "image/jpeg",
            "image/jpg",
            "image/png"
    );
    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024; // 10 MB

    @Value("${file.upload.dir}")
    private String uploadDir;

    // Save file to local folder
    public String saveFile(MultipartFile file) {
        try {
            log.info("Saving file: {}", file.getOriginalFilename());

            // Validate file type
            String contentType = file.getContentType();
            if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType)) {
                throw new IllegalArgumentException(
                        "Invalid file type. Only PDF, JPG, and PNG files are allowed.");
            }

            // Validate file size
            if (file.getSize() > MAX_FILE_SIZE) {
                throw new IllegalArgumentException(
                        "File size exceeds the 10 MB limit.");
            }

            // Create uploads/claims folder if not exists
            Path uploadPath = Paths.get(uploadDir);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
                log.info("Created upload directory: {}", uploadDir);
            }

            // Generate unique filename to avoid conflicts
            String originalFilename = file.getOriginalFilename();
            String fileExtension = getFileExtension(originalFilename);
            String uniqueFilename = UUID.randomUUID()
                    .toString() + fileExtension;

            // Save file to folder
            Path filePath = uploadPath.resolve(uniqueFilename);
            Files.copy(file.getInputStream(), filePath,
                    StandardCopyOption.REPLACE_EXISTING);

            log.info("File saved successfully: {}", uniqueFilename);
            return uploadDir + "/" + uniqueFilename;

        } catch (IOException ex) {
            log.error("Failed to save file: {}",
                    ex.getMessage());
            throw new RuntimeException(
                    "Failed to save file: " + ex.getMessage());
        }
    }

    // Delete file from local folder
    public void deleteFile(String filePath) {
        try {
            Path path = Paths.get(filePath);
            if (Files.exists(path)) {
                Files.delete(path);
                log.info("File deleted successfully: {}", filePath);
            } else {
                log.warn("File not found for deletion: {}", filePath);
            }
        } catch (IOException ex) {
            log.error("Failed to delete file: {}", ex.getMessage());
        }
    }

    // Get file extension helper
    private String getFileExtension(String filename) {
        if (filename != null && filename.contains(".")) {
            return filename.substring(filename.lastIndexOf("."));
        }
        return "";
    }

    // Get file path for download
    public Path getFilePath(String fileUri) {
        return Paths.get(fileUri);
    }
}