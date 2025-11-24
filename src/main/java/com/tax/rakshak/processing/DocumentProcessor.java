package com.tax.rakshak.processing;

import com.tax.rakshak.ais.AisData;
import com.tax.rakshak.ais.AisParsingService;
import com.tax.rakshak.document.Document;
import com.tax.rakshak.document.DocumentRepository;
import com.tax.rakshak.document.DocumentStatus;
import com.tax.rakshak.document.DocumentType;
import com.tax.rakshak.form16.Form16Data;
import com.tax.rakshak.form16.Form16ParsingService;
import com.tax.rakshak.notification.NotificationService;
import com.tax.rakshak.payslip.MonthlySalarySlip;
import com.tax.rakshak.payslip.PayslipParsingService;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Service for processing individual documents
 * Handles routing to appropriate parser and error handling
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DocumentProcessor {

    private final DocumentRepository documentRepository;
    private final Form16ParsingService form16ParsingService;
    private final PayslipParsingService payslipParsingService;
    private final AisParsingService aisParsingService;
    private final NotificationService notificationService;

    /**
     * Process a single document
     * Uses Resilience4j retry and circuit breaker for OCR fallback
     */
    @Retry(name = "documentProcessing", fallbackMethod = "processingFallback")
    @CircuitBreaker(name = "documentProcessing", fallbackMethod = "processingFallback")
    @Transactional
    public void processDocument(Document document) {
        log.info("Processing document ID: {}, Type: {}, User: {}", 
                document.getId(), document.getDocumentType(), document.getUser().getUsername());

        try {
            // Update status to PROCESSING
            document.setStatus(DocumentStatus.PROCESSING);
            document.setProcessedAt(LocalDateTime.now());
            documentRepository.save(document);

            String result = "FAILED";
            String parsingStatus = null;

            // Route to appropriate parser based on document type
            if (document.getDocumentType() == DocumentType.FORM16) {
                Form16Data form16Data = form16ParsingService.parseForm16(document, document.getUser().getUsername());
                parsingStatus = form16Data.getParsingStatus();
                result = mapParsingStatus(parsingStatus);
                
            } else if (document.getDocumentType() == DocumentType.PAYSLIP) {
                List<MonthlySalarySlip> salarySlips = payslipParsingService.parsePayslip(document, document.getUser().getUsername());
                if (!salarySlips.isEmpty()) {
                    parsingStatus = salarySlips.get(0).getParsingStatus();
                    result = mapParsingStatus(parsingStatus);
                }
                
            } else if (document.getDocumentType() == DocumentType.AIS || document.getDocumentType() == DocumentType.TIS) {
                AisData aisData = aisParsingService.parseAis(document, document.getUser().getUsername());
                parsingStatus = aisData.getParsingStatus();
                result = mapParsingStatus(parsingStatus);
                
            } else {
                log.warn("Unknown document type: {}", document.getDocumentType());
                result = "FAILED";
            }

            // Update document status
            if ("SUCCESS".equals(result)) {
                document.setStatus(DocumentStatus.PROCESSED);
            } else if ("PARTIAL".equals(result)) {
                document.setStatus(DocumentStatus.PARTIALLY_PROCESSED);
            } else {
                document.setStatus(DocumentStatus.FAILED);
            }

            documentRepository.save(document);

            // Send notification
            notificationService.sendProcessingCompleteNotification(
                    document.getUser(), 
                    document, 
                    result
            );

            log.info("Document processing completed. ID: {}, Result: {}", document.getId(), result);

        } catch (Exception e) {
            log.error("Document processing failed for ID: {}", document.getId(), e);
            
            // Update status to FAILED
            document.setStatus(DocumentStatus.FAILED);
            documentRepository.save(document);

            // Send failure notification
            notificationService.sendProcessingFailedNotification(
                    document.getUser(),
                    document,
                    e.getMessage()
            );

            throw new RuntimeException("Document processing failed", e);
        }
    }

    /**
     * Fallback method for Resilience4j retry and circuit breaker
     */
    @Transactional
    public void processingFallback(Document document, Exception e) {
        log.error("All retry attempts exhausted for document ID: {}. Fallback triggered.", document.getId(), e);

        // Mark as failed
        document.setStatus(DocumentStatus.FAILED);
        documentRepository.save(document);

        // Send failure notification
        notificationService.sendProcessingFailedNotification(
                document.getUser(),
                document,
                "Processing failed after multiple retry attempts. " + e.getMessage()
        );
    }

    /**
     * Map parsing status to processing result
     */
    private String mapParsingStatus(String parsingStatus) {
        if (parsingStatus == null) return "FAILED";
        
        switch (parsingStatus) {
            case "SUCCESS":
                return "SUCCESS";
            case "PARTIAL":
                return "PARTIAL";
            case "FAILED":
            default:
                return "FAILED";
        }
    }
}

