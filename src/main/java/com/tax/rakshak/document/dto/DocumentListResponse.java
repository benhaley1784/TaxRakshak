package com.tax.rakshak.document.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO for document list response (paginated)
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DocumentListResponse {
    
    private Long id;
    private String originalFilename;
    private String documentType;
    private String status;
    private Long fileSize;
    private String financialYear;
    private LocalDateTime uploadedAt;
    private LocalDateTime processedAt;
    private String thumbnailUrl;
    private String quickPreviewUrl;
}

