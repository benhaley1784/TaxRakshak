package com.tax.rakshak.document.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO for detailed document response with parsed data preview
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DocumentDetailResponse {
    
    private Long id;
    private String originalFilename;
    private String documentType;
    private String status;
    private Long fileSize;
    private String financialYear;
    private String description;
    
    // Processing metadata
    private LocalDateTime uploadedAt;
    private LocalDateTime processedAt;
    private String processingError;
    
    // Download links
    private String originalDownloadUrl;
    private String highlightedPdfUrl;
    private String signedDownloadUrl;
    
    // Parsed data preview (JSON)
    private Object parsedDataPreview;
    private String parsingStatus;
    private Double confidenceScore;
    
    // Timestamps
    private LocalDateTime createdDate;
    private LocalDateTime lastModifiedDate;
}

