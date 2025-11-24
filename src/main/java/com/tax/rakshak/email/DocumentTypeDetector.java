package com.tax.rakshak.email;

import com.tax.rakshak.document.DocumentType;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;

import java.io.File;

/**
 * Service for detecting document type from file content
 */
@Slf4j
@Service
public class DocumentTypeDetector {

    /**
     * Detect document type from file
     */
    public DocumentType detectDocumentType(File file, String filename) {
        log.info("Detecting document type for file: {}", filename);

        // Check file extension first
        String lowerFilename = filename.toLowerCase();
        
        if (lowerFilename.endsWith(".json")) {
            // JSON files are typically AIS/TIS
            return detectJsonDocumentType(file, filename);
        } else if (lowerFilename.endsWith(".pdf")) {
            // PDF files need content analysis
            return detectPdfDocumentType(file, filename);
        } else {
            log.warn("Unsupported file type: {}", filename);
            return DocumentType.OTHER;
        }
    }

    /**
     * Detect JSON document type
     */
    private DocumentType detectJsonDocumentType(File file, String filename) {
        String lowerFilename = filename.toLowerCase();
        
        // Check filename patterns
        if (lowerFilename.contains("ais") || lowerFilename.contains("annual")) {
            return DocumentType.AIS;
        } else if (lowerFilename.contains("tis") || lowerFilename.contains("tax information")) {
            return DocumentType.TIS;
        }
        
        // Default to AIS for JSON files
        return DocumentType.AIS;
    }

    /**
     * Detect PDF document type using content analysis
     */
    private DocumentType detectPdfDocumentType(File file, String filename) {
        try {
            PDDocument document = Loader.loadPDF(file);
            PDFTextStripper stripper = new PDFTextStripper();
            stripper.setStartPage(1);
            stripper.setEndPage(Math.min(2, document.getNumberOfPages())); // First 2 pages
            String text = stripper.getText(document).toLowerCase();
            document.close();

            // Detect Form-16
            if (text.contains("form 16") || 
                text.contains("form-16") ||
                text.contains("certificate under section 203") ||
                (text.contains("part a") && text.contains("part b") && text.contains("tds"))) {
                log.info("Detected: FORM16");
                return DocumentType.FORM16;
            }

            // Detect Payslip
            if (text.contains("payslip") || 
                text.contains("pay slip") ||
                text.contains("salary slip") ||
                (text.contains("basic salary") && text.contains("net pay")) ||
                (text.contains("earnings") && text.contains("deductions") && text.contains("net amount"))) {
                log.info("Detected: PAYSLIP");
                return DocumentType.PAYSLIP;
            }

            // Detect AIS/TIS
            if (text.contains("annual information statement") ||
                text.contains("ais") ||
                text.contains("tax information statement") ||
                text.contains("tis") ||
                (text.contains("tds") && text.contains("tcs") && text.contains("sft"))) {
                log.info("Detected: AIS/TIS");
                return DocumentType.AIS;
            }

            // Detect Form 26AS
            if (text.contains("form 26as") || text.contains("tax credit")) {
                log.info("Detected: FORM26AS");
                return DocumentType.FORM26AS;
            }

            // Detect Capital Gains Statement
            if (text.contains("capital gains") ||
                text.contains("equity statement") ||
                text.contains("mutual fund statement")) {
                log.info("Detected: CAPITAL_GAINS_STATEMENT");
                return DocumentType.CAPITAL_GAINS_STATEMENT;
            }

            // Check filename patterns as fallback
            String lowerFilename = filename.toLowerCase();
            if (lowerFilename.contains("form16") || lowerFilename.contains("form-16")) {
                return DocumentType.FORM16;
            } else if (lowerFilename.contains("payslip") || lowerFilename.contains("salary")) {
                return DocumentType.PAYSLIP;
            } else if (lowerFilename.contains("ais") || lowerFilename.contains("tis")) {
                return DocumentType.AIS;
            }

            log.warn("Could not detect document type, defaulting to OTHER");
            return DocumentType.OTHER;

        } catch (Exception e) {
            log.error("Error detecting PDF document type", e);
            return DocumentType.OTHER;
        }
    }

    /**
     * Detect financial year from content
     */
    public String detectFinancialYear(File file, String filename) {
        // Try to extract from filename first
        String fy = extractFYFromFilename(filename);
        if (fy != null) return fy;

        // Try to extract from PDF content
        try {
            PDDocument document = Loader.loadPDF(file);
            PDFTextStripper stripper = new PDFTextStripper();
            stripper.setStartPage(1);
            stripper.setEndPage(1);
            String text = stripper.getText(document);
            document.close();

            // Look for patterns like "2023-24", "2023-2024", "FY 2023-24"
            java.util.regex.Pattern pattern = java.util.regex.Pattern.compile(
                "(20\\d{2})[-\\s]*(20)?\\d{2}",
                java.util.regex.Pattern.CASE_INSENSITIVE
            );
            java.util.regex.Matcher matcher = pattern.matcher(text);
            
            if (matcher.find()) {
                String year1 = matcher.group(1);
                String year2 = matcher.group(2) != null ? matcher.group(2) : "";
                
                // Format as YYYY-YYYY
                int y1 = Integer.parseInt(year1);
                int y2 = year2.isEmpty() ? y1 + 1 : Integer.parseInt(year2);
                
                return String.format("%d-%d", y1, y2);
            }

        } catch (Exception e) {
            log.debug("Could not extract financial year from content", e);
        }

        // Return current financial year as default
        java.time.LocalDate now = java.time.LocalDate.now();
        int year = now.getYear();
        int month = now.getMonthValue();
        
        if (month >= 4) {
            return String.format("%d-%d", year, year + 1);
        } else {
            return String.format("%d-%d", year - 1, year);
        }
    }

    /**
     * Extract financial year from filename
     */
    private String extractFYFromFilename(String filename) {
        java.util.regex.Pattern pattern = java.util.regex.Pattern.compile(
            "(20\\d{2})[-_]?(20)?\\d{2}",
            java.util.regex.Pattern.CASE_INSENSITIVE
        );
        java.util.regex.Matcher matcher = pattern.matcher(filename);
        
        if (matcher.find()) {
            String year1 = matcher.group(1);
            String year2 = matcher.group(2) != null ? matcher.group(2) : "";
            
            int y1 = Integer.parseInt(year1);
            int y2 = year2.isEmpty() ? y1 + 1 : Integer.parseInt(year2);
            
            return String.format("%d-%d", y1, y2);
        }
        
        return null;
    }
}

