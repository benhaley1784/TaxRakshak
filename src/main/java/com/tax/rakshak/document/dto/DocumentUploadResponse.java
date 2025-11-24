package com.tax.rakshak.document.dto;

import com.tax.rakshak.document.DocumentStatus;
import com.tax.rakshak.document.DocumentType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO for document upload response
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DocumentUploadResponse {

    private Long documentId;
    private String originalFilename;
    private DocumentType documentType;
    private DocumentStatus status;
    private Long fileSize;
    private String signedUrl;
    private LocalDateTime urlExpiresAt;
    private LocalDateTime uploadedAt;
    private String message;
}

