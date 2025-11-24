package com.tax.rakshak.service;

import com.tax.rakshak.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.util.UUID;

/**
 * Service for file storage with encryption
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FileStorageService {

    private final FileEncryptionService encryptionService;

    @Value("${file.upload.dir:uploads}")
    private String uploadDir;

    @Value("${file.encryption.enabled:true}")
    private boolean encryptionEnabled;

    /**
     * Store file with encryption and return stored filename
     */
    public StoredFileInfo storeFile(MultipartFile file) throws Exception {
        try {
            // Validate file
            validateFile(file);

            // Create uploads directory if not exists
            createUploadDirectory();

            // Generate UUID filename
            String originalFilename = file.getOriginalFilename();
            String extension = getFileExtension(originalFilename);
            String storedFilename = UUID.randomUUID().toString() + extension;
            Path storedPath = Paths.get(uploadDir, storedFilename);

            // Read file bytes
            byte[] fileBytes = file.getBytes();

            // Calculate checksum before encryption
            String checksum = calculateChecksum(fileBytes);

            // Encrypt if enabled
            byte[] dataToStore = fileBytes;
            boolean encrypted = false;
            if (encryptionEnabled) {
                dataToStore = encryptionService.encrypt(fileBytes);
                encrypted = true;
                log.info("File encrypted: {}", storedFilename);
            }

            // Store file
            Files.write(storedPath, dataToStore);

            log.info("File stored successfully: {} (Original: {})", storedFilename, originalFilename);

            return StoredFileInfo.builder()
                    .storedFilename(storedFilename)
                    .storedPath(storedPath.toString())
                    .originalFilename(originalFilename)
                    .fileSize(file.getSize())
                    .contentType(file.getContentType())
                    .checksum(checksum)
                    .encrypted(encrypted)
                    .build();

        } catch (IOException e) {
            log.error("Failed to store file: {}", e.getMessage());
            throw new BusinessException("Failed to store file", "FILE_STORAGE_ERROR");
        }
    }

    /**
     * Store encrypted file bytes with custom filename
     * Used for email forwarding where content is already encrypted
     */
    public String storeFile(byte[] encryptedContent, String storedFilename) throws Exception {
        try {
            // Create uploads directory if not exists
            createUploadDirectory();

            // Store file
            Path storedPath = Paths.get(uploadDir, storedFilename);
            Files.write(storedPath, encryptedContent);

            log.info("Encrypted file stored successfully: {}", storedFilename);

            return storedPath.toString();

        } catch (IOException e) {
            log.error("Failed to store encrypted file: {}", e.getMessage());
            throw new BusinessException("Failed to store file", "FILE_STORAGE_ERROR");
        }
    }

    /**
     * Retrieve and decrypt file
     */
    public byte[] retrieveFile(String storedFilename, boolean isEncrypted) throws Exception {
        try {
            Path filePath = Paths.get(uploadDir, storedFilename);

            if (!Files.exists(filePath)) {
                throw new BusinessException("File not found", "FILE_NOT_FOUND");
            }

            byte[] fileBytes = Files.readAllBytes(filePath);

            // Decrypt if needed
            if (isEncrypted) {
                fileBytes = encryptionService.decrypt(fileBytes);
                log.debug("File decrypted: {}", storedFilename);
            }

            return fileBytes;

        } catch (IOException e) {
            log.error("Failed to retrieve file: {}", e.getMessage());
            throw new BusinessException("Failed to retrieve file", "FILE_RETRIEVAL_ERROR");
        }
    }

    /**
     * Delete file from storage
     */
    public void deleteFile(String storedFilename) {
        try {
            Path filePath = Paths.get(uploadDir, storedFilename);
            Files.deleteIfExists(filePath);
            log.info("File deleted: {}", storedFilename);
        } catch (IOException e) {
            log.error("Failed to delete file {}: {}", storedFilename, e.getMessage());
        }
    }

    /**
     * Validate uploaded file
     */
    private void validateFile(MultipartFile file) {
        if (file.isEmpty()) {
            throw new BusinessException("File is empty", "EMPTY_FILE");
        }

        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || originalFilename.trim().isEmpty()) {
            throw new BusinessException("Invalid filename", "INVALID_FILENAME");
        }

        // Check for path traversal
        if (originalFilename.contains("..")) {
            throw new BusinessException("Invalid filename contains path traversal", "INVALID_FILENAME");
        }
    }

    /**
     * Create upload directory
     */
    private void createUploadDirectory() throws IOException {
        Path uploadPath = Paths.get(uploadDir);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
            log.info("Created upload directory: {}", uploadDir);
        }
    }

    /**
     * Get file extension
     */
    private String getFileExtension(String filename) {
        if (filename == null) {
            return "";
        }
        int lastDot = filename.lastIndexOf('.');
        return lastDot > 0 ? filename.substring(lastDot) : "";
    }

    /**
     * Calculate SHA-256 checksum
     */
    private String calculateChecksum(byte[] data) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] hash = digest.digest(data);
        StringBuilder hexString = new StringBuilder();
        for (byte b : hash) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) hexString.append('0');
            hexString.append(hex);
        }
        return hexString.toString();
    }

    /**
     * Stored file information
     */
    @lombok.Data
    @lombok.Builder
    public static class StoredFileInfo {
        private String storedFilename;
        private String storedPath;
        private String originalFilename;
        private Long fileSize;
        private String contentType;
        private String checksum;
        private Boolean encrypted;
    }
}

