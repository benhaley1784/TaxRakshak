package com.tax.rakshak.processing;

import com.tax.rakshak.document.Document;
import com.tax.rakshak.document.DocumentRepository;
import com.tax.rakshak.document.DocumentStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;

/**
 * Scheduled job for processing pending documents
 * Runs every 30 seconds and processes documents in parallel using virtual threads
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DocumentProcessingJob {

    private final DocumentRepository documentRepository;
    private final DocumentProcessor documentProcessor;
    private final ExecutorService documentProcessingExecutor;

    // Semaphore to limit concurrent processing to 10
    private final Semaphore processingLimiter = new Semaphore(10);

    /**
     * Process pending documents every 30 seconds
     */
    @Scheduled(fixedDelay = 30000, initialDelay = 10000)
    public void processPendingDocuments() {
        log.info("Starting document processing job at {}", LocalDateTime.now());

        try {
            // Find all pending documents
            List<Document> pendingDocuments = documentRepository.findByStatus(DocumentStatus.PENDING);

            if (pendingDocuments.isEmpty()) {
                log.debug("No pending documents found");
                return;
            }

            log.info("Found {} pending documents to process", pendingDocuments.size());

            // Process documents in parallel using virtual threads
            for (Document document : pendingDocuments) {
                // Try to acquire permit (non-blocking)
                if (processingLimiter.tryAcquire()) {
                    // Submit processing task to virtual thread executor
                    documentProcessingExecutor.submit(() -> {
                        try {
                            documentProcessor.processDocument(document);
                        } catch (Exception e) {
                            log.error("Error processing document ID: {}", document.getId(), e);
                        } finally {
                            // Release permit when done
                            processingLimiter.release();
                        }
                    });
                } else {
                    log.warn("Max concurrent processing limit reached. Document ID: {} will be processed in next cycle", 
                            document.getId());
                }
            }

            log.info("Document processing job completed. Submitted {} documents for processing", 
                    pendingDocuments.size());

        } catch (Exception e) {
            log.error("Error in document processing job", e);
        }
    }

    /**
     * Process stuck documents (PROCESSING for more than 10 minutes)
     * Runs every 5 minutes
     */
    @Scheduled(fixedDelay = 300000, initialDelay = 60000)
    public void processStuckDocuments() {
        log.info("Checking for stuck documents at {}", LocalDateTime.now());

        try {
            // Find documents stuck in PROCESSING state
            List<Document> stuckDocuments = documentRepository.findByStatusAndProcessedAtBefore(
                    DocumentStatus.PROCESSING,
                    LocalDateTime.now().minusMinutes(10)
            );

            if (stuckDocuments.isEmpty()) {
                log.debug("No stuck documents found");
                return;
            }

            log.warn("Found {} stuck documents. Resetting to PENDING", stuckDocuments.size());

            // Reset stuck documents to PENDING
            for (Document document : stuckDocuments) {
                document.setStatus(DocumentStatus.PENDING);
                documentRepository.save(document);
                log.info("Reset stuck document ID: {} to PENDING", document.getId());
            }

        } catch (Exception e) {
            log.error("Error processing stuck documents", e);
        }
    }

    /**
     * Get processing statistics
     * Runs every minute
     */
    @Scheduled(fixedDelay = 60000, initialDelay = 30000)
    public void logProcessingStatistics() {
        try {
            long pendingCount = documentRepository.countByStatus(DocumentStatus.PENDING);
            long processingCount = documentRepository.countByStatus(DocumentStatus.PROCESSING);
            long processedCount = documentRepository.countByStatus(DocumentStatus.PROCESSED);
            long failedCount = documentRepository.countByStatus(DocumentStatus.FAILED);

            log.info("Document Processing Stats - Pending: {}, Processing: {}, Processed: {}, Failed: {}", 
                    pendingCount, processingCount, processedCount, failedCount);

        } catch (Exception e) {
            log.error("Error getting processing statistics", e);
        }
    }

    /**
     * Graceful shutdown
     */
    public void shutdown() {
        log.info("Shutting down document processing job");
        documentProcessingExecutor.shutdown();
        try {
            if (!documentProcessingExecutor.awaitTermination(60, TimeUnit.SECONDS)) {
                documentProcessingExecutor.shutdownNow();
            }
        } catch (InterruptedException e) {
            documentProcessingExecutor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}

