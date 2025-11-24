package com.tax.rakshak.document;

import com.tax.rakshak.user.User;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * Document entity for storing uploaded file metadata
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(
    name = "documents",
    indexes = {
        @Index(name = "idx_document_user_id", columnList = "user_id"),
        @Index(name = "idx_document_type", columnList = "document_type"),
        @Index(name = "idx_document_status", columnList = "status"),
        @Index(name = "idx_document_created", columnList = "created_date")
    }
)
@EntityListeners(AuditingEntityListener.class)
public class Document {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "original_filename", nullable = false, length = 255)
    private String originalFilename;

    @Column(name = "stored_filename", nullable = false, unique = true, length = 255)
    private String storedFilename;

    @Column(name = "stored_path", nullable = false, length = 500)
    private String storedPath;

    @Enumerated(EnumType.STRING)
    @Column(name = "document_type", nullable = false, length = 50)
    private DocumentType documentType;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private DocumentStatus status = DocumentStatus.PENDING;

    @Column(name = "file_size")
    private Long fileSize;

    @Column(name = "content_type", length = 100)
    private String contentType;

    @Column(name = "encrypted")
    @Builder.Default
    private Boolean encrypted = true;

    @Column(name = "encryption_key_id", length = 100)
    private String encryptionKeyId;

    @Column(name = "virus_scan_status", length = 20)
    private String virusScanStatus;

    @Column(name = "virus_scan_date")
    private LocalDateTime virusScanDate;

    @Column(name = "checksum", length = 64)
    private String checksum;

    @Column(name = "financial_year", length = 10)
    private String financialYear;

    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "processing_error", length = 1000)
    private String processingError;

    @Column(name = "processed_at")
    private LocalDateTime processedAt;

    @Column(name = "email_forwarded")
    @Builder.Default
    private Boolean emailForwarded = false;

    @Column(name = "sender_email", length = 255)
    private String senderEmail;

    @Column(name = "email_subject", length = 500)
    private String emailSubject;

    @CreatedDate
    @Column(name = "created_date", nullable = false, updatable = false)
    private LocalDateTime createdDate;

    @LastModifiedDate
    @Column(name = "last_modified_date")
    private LocalDateTime lastModifiedDate;

    @Column(name = "expiry_date")
    private LocalDateTime expiryDate;

    /**
     * Check if document is successfully processed
     */
    public boolean isProcessed() {
        return DocumentStatus.PROCESSED.equals(status);
    }

    /**
     * Check if document has failed
     */
    public boolean hasFailed() {
        return DocumentStatus.FAILED.equals(status) || 
               DocumentStatus.INFECTED.equals(status);
    }

    // Convenience methods for compatibility
    public Long getUserId() {
        return user != null ? user.getId() : null;
    }

    public LocalDateTime getUploadedAt() {
        return createdDate;
    }

    public DocumentStatus getDocumentStatus() {
        return status;
    }

    public void setDocumentStatus(DocumentStatus status) {
        this.status = status;
    }
}

