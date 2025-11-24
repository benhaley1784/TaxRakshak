package com.tax.rakshak.admin.dto;

import com.tax.rakshak.document.Document;
import com.tax.rakshak.document.DocumentType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO for failed document parsings
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FailedParsingDto {

    private Long documentId;
    private Long userId;
    private String userEmail;
    private DocumentType documentType;
    private String originalFilename;
    private String errorMessage;
    private LocalDateTime uploadedAt;
    private LocalDateTime failedAt;
    private Integer retryCount;
    
    public static FailedParsingDto fromDocument(Document document, String userEmail) {
        return FailedParsingDto.builder()
                .documentId(document.getId())
                .userId(document.getUserId())
                .userEmail(userEmail)
                .documentType(document.getDocumentType())
                .originalFilename(document.getOriginalFilename())
                .errorMessage(document.getProcessingError())
                .uploadedAt(document.getUploadedAt())
                .failedAt(document.getProcessedAt())
                .retryCount(0) // TODO: Add retry count to Document entity
                .build();
    }
}

