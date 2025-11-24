package com.tax.rakshak.email;

import com.tax.rakshak.document.Document;
import com.tax.rakshak.document.DocumentRepository;
import com.tax.rakshak.document.DocumentStatus;
import com.tax.rakshak.document.DocumentType;
import com.tax.rakshak.service.FileEncryptionService;
import com.tax.rakshak.service.FileStorageService;
import com.tax.rakshak.user.User;
import com.tax.rakshak.user.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Service for processing forwarded emails and creating documents
 * This is the "magic forward" feature orchestrator
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EmailForwardService {

    private final UserRepository userRepository;
    private final DocumentRepository documentRepository;
    private final FileStorageService fileStorageService;
    private final FileEncryptionService fileEncryptionService;
    private final DocumentTypeDetector documentTypeDetector;
    private final UserEmailService userEmailService;

    @Value("${app.file.upload-dir}")
    private String uploadDir;

    /**
     * Process forwarded email with attachments
     * 
     * @param toEmail Recipient email (e.g., user123@taxrakshak.in)
     * @param fromEmail Sender email
     * @param subject Email subject
     * @param attachments List of attachments
     * @return List of created documents
     */
    @Transactional
    public List<Document> processForwardedEmail(
            String toEmail, 
            String fromEmail, 
            String subject,
            List<EmailAttachment> attachments) {

        log.info("Processing forwarded email from {} to {}", fromEmail, toEmail);

        List<Document> createdDocuments = new ArrayList<>();

        try {
            // Validate system email
            if (!userEmailService.isSystemEmail(toEmail)) {
                log.warn("Email not for our system: {}", toEmail);
                return createdDocuments;
            }

            // Find user by email
            User user = findUserBySystemEmail(toEmail);
            if (user == null) {
                log.error("Could not find user for email: {}", toEmail);
                return createdDocuments;
            }

            log.info("Found user: {} for email: {}", user.getUsername(), toEmail);

            // Verify sender email matches user's registered email (optional security check)
            if (user.getEmail() != null && !user.getEmail().isEmpty()) {
                if (!fromEmail.equalsIgnoreCase(user.getEmail())) {
                    log.warn("Sender email {} does not match user's registered email {}", 
                            fromEmail, user.getEmail());
                    // Still process, but log warning
                }
            }

            // Process each attachment
            for (EmailAttachment attachment : attachments) {
                try {
                    Document document = processAttachment(user, attachment, subject, fromEmail);
                    if (document != null) {
                        createdDocuments.add(document);
                        log.info("Created document ID: {} from attachment: {}", 
                                document.getId(), attachment.getFilename());
                    }
                } catch (Exception e) {
                    log.error("Failed to process attachment: {}", attachment.getFilename(), e);
                }
            }

            log.info("Processed email: created {} documents for user {}", 
                    createdDocuments.size(), user.getUsername());

        } catch (Exception e) {
            log.error("Error processing forwarded email", e);
        }

        return createdDocuments;
    }

    /**
     * Process single attachment
     */
    private Document processAttachment(User user, EmailAttachment attachment, 
            String emailSubject, String senderEmail) throws Exception {

        log.info("Processing attachment: {} ({})", attachment.getFilename(), attachment.getContentType());

        // Save attachment to temp file
        File tempFile = saveTempFile(attachment);

        try {
            // Detect document type
            DocumentType documentType = documentTypeDetector.detectDocumentType(
                    tempFile, 
                    attachment.getFilename()
            );

            // Skip if not a supported type
            if (documentType == DocumentType.OTHER) {
                log.warn("Skipping unsupported document type: {}", attachment.getFilename());
                return null;
            }

            // Detect financial year
            String financialYear = documentTypeDetector.detectFinancialYear(
                    tempFile,
                    attachment.getFilename()
            );

            // Generate unique stored filename
            String storedFilename = UUID.randomUUID().toString() + 
                    getFileExtension(attachment.getFilename());

            // Encrypt file
            byte[] fileContent = java.nio.file.Files.readAllBytes(tempFile.toPath());
            byte[] encryptedContent = fileEncryptionService.encrypt(fileContent);

            // Store encrypted file
            String storedPath = fileStorageService.storeFile(
                    encryptedContent,
                    storedFilename
            );

            // Create document entity
            Document document = Document.builder()
                    .user(user)
                    .originalFilename(attachment.getFilename())
                    .storedFilename(storedFilename)
                    .storedPath(storedPath)
                    .documentType(documentType)
                    .status(DocumentStatus.PENDING)
                    .fileSize((long) encryptedContent.length)
                    .contentType(attachment.getContentType())
                    .encrypted(true)
                    .financialYear(financialYear)
                    .emailForwarded(true)
                    .senderEmail(senderEmail)
                    .emailSubject(emailSubject)
                    .description("Auto-imported via email")
                    .build();

            // Save document
            Document savedDocument = documentRepository.save(document);

            log.info("Document created successfully: ID={}, Type={}, FY={}", 
                    savedDocument.getId(), documentType, financialYear);

            return savedDocument;

        } finally {
            // Clean up temp file
            if (tempFile.exists()) {
                tempFile.delete();
            }
        }
    }

    /**
     * Find user by system email
     */
    private User findUserBySystemEmail(String systemEmail) {
        // Extract user ID from email
        Long userId = userEmailService.extractUserId(systemEmail);
        
        if (userId != null) {
            return userRepository.findById(userId).orElse(null);
        }

        // For hash-based emails, we need to search all users
        // This could be optimized with a dedicated mapping table
        List<User> allUsers = userRepository.findAll();
        for (User user : allUsers) {
            String userEmail = userEmailService.generateUserEmail(user);
            if (userEmail.equalsIgnoreCase(systemEmail)) {
                return user;
            }
        }

        return null;
    }

    /**
     * Save attachment to temporary file
     */
    private File saveTempFile(EmailAttachment attachment) throws Exception {
        File tempFile = File.createTempFile("email_attachment_", 
                getFileExtension(attachment.getFilename()));
        
        try (FileOutputStream fos = new FileOutputStream(tempFile)) {
            fos.write(attachment.getContent());
        }
        
        return tempFile;
    }

    /**
     * Get file extension
     */
    private String getFileExtension(String filename) {
        int dotIndex = filename.lastIndexOf('.');
        return dotIndex > 0 ? filename.substring(dotIndex) : "";
    }

    /**
     * Email attachment class
     */
    public static class EmailAttachment {
        private final String filename;
        private final String contentType;
        private final byte[] content;

        public EmailAttachment(String filename, String contentType, byte[] content) {
            this.filename = filename;
            this.contentType = contentType;
            this.content = content;
        }

        public String getFilename() {
            return filename;
        }

        public String getContentType() {
            return contentType;
        }

        public byte[] getContent() {
            return content;
        }
    }
}

