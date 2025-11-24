package com.tax.rakshak.document.dto;

import com.tax.rakshak.document.DocumentType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for document upload request metadata
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DocumentUploadRequest {

    @NotNull(message = "Document type is required")
    private DocumentType documentType;

    @Size(max = 10, message = "Financial year format: YYYY-YYYY")
    private String financialYear;

    @Size(max = 500, message = "Description cannot exceed 500 characters")
    private String description;
}

