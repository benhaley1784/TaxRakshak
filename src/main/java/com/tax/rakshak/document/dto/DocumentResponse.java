package com.tax.rakshak.document.dto;

import com.tax.rakshak.document.DocumentStatus;
import com.tax.rakshak.document.DocumentType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO for document information response
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DocumentResponse {

    private Long id;
    private String originalFilename;
    private DocumentType documentType;
    private DocumentStatus status;
    private Long fileSize;
    private String financialYear;
    private String description;
    private LocalDateTime uploadedAt;
    private LocalDateTime lastModifiedDate;
    private Boolean encrypted;
    private String virusScanStatus;
}

