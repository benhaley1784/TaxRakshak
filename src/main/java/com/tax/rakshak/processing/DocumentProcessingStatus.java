package com.tax.rakshak.processing;

/**
 * Enum for document processing status
 */
public enum DocumentProcessingStatus {
    PENDING("Pending processing"),
    PROCESSING("Currently being processed"),
    COMPLETED("Processing completed successfully"),
    FAILED("Processing failed"),
    PARTIAL("Partially processed");

    private final String description;

    DocumentProcessingStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}

