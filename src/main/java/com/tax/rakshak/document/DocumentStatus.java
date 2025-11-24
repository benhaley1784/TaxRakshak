package com.tax.rakshak.document;

/**
 * Enum for document processing status
 */
public enum DocumentStatus {
    PENDING("Pending processing"),
    SCANNING("Virus scanning in progress"),
    PROCESSING("Processing in progress"),
    PROCESSED("Successfully processed"),
    PARTIALLY_PROCESSED("Partially processed"),
    FAILED("Processing failed"),
    INFECTED("Virus detected"),
    ARCHIVED("Archived"),
    DELETED("Deleted");

    private final String description;

    DocumentStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}

