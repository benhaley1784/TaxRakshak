package com.tax.rakshak.service;

import com.tax.rakshak.document.Document;
import com.tax.rakshak.document.DocumentRepository;
import com.tax.rakshak.document.DocumentStatus;
import com.tax.rakshak.document.dto.DocumentResponse;
import com.tax.rakshak.document.dto.DocumentUploadRequest;
import com.tax.rakshak.document.dto.DocumentUploadResponse;
import com.tax.rakshak.exception.BusinessException;
import com.tax.rakshak.exception.ResourceNotFoundException;
import com.tax.rakshak.service.ClamAVService.ScanResult;
import com.tax.rakshak.service.FileStorageService.StoredFileInfo;
import com.tax.rakshak.user.User;
import com.tax.rakshak.user.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;

/**
 * Service for document upload and management
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DocumentUploadService {

    private final DocumentRepository documentRepository;
    private final UserRepository userRepository;
    private final FileStorageService fileStorageService;
    private final ClamAVService clamAVService;
    private final SignedUrlService signedUrlService;

    @Value("${file.max.size:10485760}") // 10MB default
    private long maxFileSize;

    @Value("${file.max.storage.per.user:104857600}") // 100MB default per user
    private long maxStoragePerUser;

    /**
     * Upload document with virus scanning and encryption
     */
    @Transactional
    public DocumentUploadResponse uploadDocument(
            MultipartFile file,
            DocumentUploadRequest request,
            String username) throws Exception {

        log.info("Document upload request from user: {}", username);

        // Find user
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User", "username", username));

        // Validate file size
        validateFileSize(file);

        // Check user storage quota
        checkStorageQuota(user, file.getSize());

        // Scan for viruses
        byte[] fileBytes = file.getBytes();
        ScanResult scanResult = clamAVService.scanFile(fileBytes);

        if (!scanResult.isClean()) {
            log.warn("Virus detected in uploaded file from user: {}", username);
            
            // Save document with INFECTED status
            Document infectedDoc = createDocument(file, request, user);
            infectedDoc.setStatus(DocumentStatus.INFECTED);
            infectedDoc.setVirusScanStatus(scanResult.getStatus());
            infectedDoc.setProcessingError("Virus detected: " + scanResult.getMessage());
            documentRepository.save(infectedDoc);

            throw new BusinessException(
                    "File contains virus: " + scanResult.getMessage(),
                    "VIRUS_DETECTED"
            );
        }

        // Store encrypted file
        StoredFileInfo storedInfo = fileStorageService.storeFile(file);

        // Create document record
        Document document = createDocument(file, request, user);
        document.setStoredFilename(storedInfo.getStoredFilename());
        document.setStoredPath(storedInfo.getStoredPath());
        document.setFileSize(storedInfo.getFileSize());
        document.setContentType(storedInfo.getContentType());
        document.setChecksum(storedInfo.getChecksum());
        document.setEncrypted(storedInfo.getEncrypted());
        document.setStatus(DocumentStatus.PROCESSED);
        document.setVirusScanStatus(scanResult.getStatus());
        document.setVirusScanDate(LocalDateTime.now());

        Document savedDocument = documentRepository.save(document);

        // Generate signed URL
        String signedUrl = signedUrlService.generateSignedUrl(
                savedDocument.getId(),
                savedDocument.getStoredFilename()
        );
        LocalDateTime urlExpiresAt = LocalDateTime.now().plusMinutes(
                signedUrlService.getValidityMinutes()
        );

        log.info("Document uploaded successfully. ID: {}, User: {}", 
                savedDocument.getId(), username);

        return DocumentUploadResponse.builder()
                .documentId(savedDocument.getId())
                .originalFilename(savedDocument.getOriginalFilename())
                .documentType(savedDocument.getDocumentType())
                .status(savedDocument.getStatus())
                .fileSize(savedDocument.getFileSize())
                .signedUrl(signedUrl)
                .urlExpiresAt(urlExpiresAt)
                .uploadedAt(savedDocument.getCreatedDate())
                .message("Document uploaded and processed successfully")
                .build();
    }

    /**
     * Get document by ID (only for owner)
     */
    public DocumentResponse getDocument(Long documentId, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User", "username", username));

        Document document = documentRepository.findByIdAndUser(documentId, user)
                .orElseThrow(() -> new ResourceNotFoundException("Document", "id", documentId));

        return mapToResponse(document);
    }

    /**
     * Get all documents for user
     */
    public Page<DocumentResponse> getUserDocuments(String username, Pageable pageable) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User", "username", username));

        return documentRepository.findByUser(user, pageable)
                .map(this::mapToResponse);
    }

    /**
     * Generate new signed URL for existing document
     */
    public String generateDownloadUrl(Long documentId, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User", "username", username));

        Document document = documentRepository.findByIdAndUser(documentId, user)
                .orElseThrow(() -> new ResourceNotFoundException("Document", "id", documentId));

        return signedUrlService.generateSignedUrl(document.getId(), document.getStoredFilename());
    }

    /**
     * Delete document (soft delete)
     */
    @Transactional
    public void deleteDocument(Long documentId, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User", "username", username));

        Document document = documentRepository.findByIdAndUser(documentId, user)
                .orElseThrow(() -> new ResourceNotFoundException("Document", "id", documentId));

        // Soft delete
        document.setStatus(DocumentStatus.DELETED);
        documentRepository.save(document);

        // Optionally delete physical file
        // fileStorageService.deleteFile(document.getStoredFilename());

        log.info("Document deleted. ID: {}, User: {}", documentId, username);
    }

    /**
     * Validate file size
     */
    private void validateFileSize(MultipartFile file) {
        if (file.getSize() > maxFileSize) {
            long maxSizeMB = maxFileSize / (1024 * 1024);
            throw new BusinessException(
                    "File size exceeds maximum allowed size of " + maxSizeMB + " MB",
                    "FILE_TOO_LARGE"
            );
        }
    }

    /**
     * Check user storage quota
     */
    private void checkStorageQuota(User user, long fileSize) {
        Long currentUsage = documentRepository.getTotalStorageUsedByUser(user);
        if (currentUsage == null) {
            currentUsage = 0L;
        }

        if (currentUsage + fileSize > maxStoragePerUser) {
            long maxStorageMB = maxStoragePerUser / (1024 * 1024);
            throw new BusinessException(
                    "Storage quota exceeded. Maximum allowed: " + maxStorageMB + " MB",
                    "STORAGE_QUOTA_EXCEEDED"
            );
        }
    }

    /**
     * Create document entity
     */
    private Document createDocument(MultipartFile file, DocumentUploadRequest request, User user) {
        return Document.builder()
                .user(user)
                .originalFilename(file.getOriginalFilename())
                .documentType(request.getDocumentType())
                .financialYear(request.getFinancialYear())
                .description(request.getDescription())
                .status(DocumentStatus.PENDING)
                .build();
    }

    /**
     * Map Document entity to response DTO
     */
    private DocumentResponse mapToResponse(Document document) {
        return DocumentResponse.builder()
                .id(document.getId())
                .originalFilename(document.getOriginalFilename())
                .documentType(document.getDocumentType())
                .status(document.getStatus())
                .fileSize(document.getFileSize())
                .financialYear(document.getFinancialYear())
                .description(document.getDescription())
                .uploadedAt(document.getCreatedDate())
                .lastModifiedDate(document.getLastModifiedDate())
                .encrypted(document.getEncrypted())
                .virusScanStatus(document.getVirusScanStatus())
                .build();
    }
}

