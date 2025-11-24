package com.tax.rakshak.notice;

import com.tax.rakshak.document.Document;
import com.tax.rakshak.document.DocumentRepository;
import com.tax.rakshak.document.DocumentStatus;
import com.tax.rakshak.exception.ResourceNotFoundException;
import com.tax.rakshak.service.FileStorageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.time.LocalDate;
import java.util.List;

/**
 * Service for managing IT notices
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class NoticeService {

    private final NoticeRepository noticeRepository;
    private final NoticeParsingService parsingService;
    private final NoticeResponseGenerator responseGenerator;
    private final DocumentRepository documentRepository;
    private final FileStorageService fileStorageService;

    /**
     * Process uploaded notice PDF
     */
    @Transactional
    public Notice processNotice(Long userId, Long documentId) throws Exception {
        log.info("Processing notice for user: {}, document: {}", userId, documentId);

        // Get document
        Document document = documentRepository.findById(documentId)
                .orElseThrow(() -> new ResourceNotFoundException("Document not found: " + documentId));

        if (!document.getUserId().equals(userId)) {
            throw new IllegalArgumentException("Document does not belong to user");
        }

        // Update document status
        document.setDocumentStatus(DocumentStatus.PROCESSING);
        documentRepository.save(document);

        try {
            // Get file from storage
            File pdfFile = new File(document.getStoredPath());

            // Parse notice
            Notice notice = parsingService.parseNotice(pdfFile);

            // Set user and document IDs
            notice.setUserId(userId);
            notice.setDocumentId(documentId);

            // Generate response suggestions
            String suggestedResponse = responseGenerator.generateSuggestedResponse(notice);
            notice.setSuggestedResponse(suggestedResponse);

            String guidelines = responseGenerator.generateResponseGuidelines(notice);
            notice.setResponseGuidelines(guidelines);

            String requiredDocs = responseGenerator.generateRequiredDocuments(notice);
            notice.setRequiredDocuments(requiredDocs);

            String preFilledJson = responseGenerator.generatePreFilledReplyJson(notice);
            notice.setPreFilledReplyJson(preFilledJson);

            // Save notice
            Notice savedNotice = noticeRepository.save(notice);

            // Update document status
            document.setDocumentStatus(DocumentStatus.PROCESSED);
            documentRepository.save(document);

            log.info("Notice processed successfully: ID={}, DIN={}, Type={}", 
                    savedNotice.getId(), savedNotice.getDin(), savedNotice.getNoticeType());

            return savedNotice;

        } catch (Exception e) {
            log.error("Error processing notice", e);
            document.setDocumentStatus(DocumentStatus.FAILED);
            document.setProcessingError(e.getMessage());
            documentRepository.save(document);
            throw e;
        }
    }

    /**
     * Get notice by ID
     */
    public Notice getNoticeById(Long noticeId, Long userId) {
        Notice notice = noticeRepository.findById(noticeId)
                .orElseThrow(() -> new ResourceNotFoundException("Notice not found: " + noticeId));

        if (!notice.getUserId().equals(userId)) {
            throw new IllegalArgumentException("Notice does not belong to user");
        }

        return notice;
    }

    /**
     * Get all notices for user (paginated)
     */
    public Page<Notice> getUserNotices(Long userId, Pageable pageable) {
        return noticeRepository.findByUserId(userId, pageable);
    }

    /**
     * Get notices by status
     */
    public List<Notice> getNoticesByStatus(Long userId, Notice.NoticeStatus status) {
        return noticeRepository.findByUserIdAndStatus(userId, status);
    }

    /**
     * Get active notices (pending or under review)
     */
    public List<Notice> getActiveNotices(Long userId) {
        return noticeRepository.findActiveNoticesByUserId(userId);
    }

    /**
     * Get upcoming due dates
     */
    public List<Notice> getUpcomingDueDates(Long userId, int days) {
        LocalDate futureDate = LocalDate.now().plusDays(days);
        return noticeRepository.findUpcomingDueDatesByUserId(userId, futureDate);
    }

    /**
     * Update notice status
     */
    @Transactional
    public Notice updateNoticeStatus(Long noticeId, Long userId, Notice.NoticeStatus newStatus) {
        Notice notice = getNoticeById(noticeId, userId);
        notice.setStatus(newStatus);
        return noticeRepository.save(notice);
    }

    /**
     * Submit user response
     */
    @Transactional
    public Notice submitUserResponse(Long noticeId, Long userId, String response, String ackNumber) {
        Notice notice = getNoticeById(noticeId, userId);
        
        notice.setUserResponse(response);
        notice.setUserResponseDate(LocalDate.now());
        notice.setResponseAcknowledgementNumber(ackNumber);
        notice.setStatus(Notice.NoticeStatus.SUBMITTED);

        return noticeRepository.save(notice);
    }

    /**
     * Mark notice as resolved
     */
    @Transactional
    public Notice markAsResolved(Long noticeId, Long userId) {
        Notice notice = getNoticeById(noticeId, userId);
        notice.setStatus(Notice.NoticeStatus.RESOLVED);
        return noticeRepository.save(notice);
    }

    /**
     * Escalate notice (needs professional help)
     */
    @Transactional
    public Notice escalateNotice(Long noticeId, Long userId) {
        Notice notice = getNoticeById(noticeId, userId);
        notice.setStatus(Notice.NoticeStatus.ESCALATED);
        return noticeRepository.save(notice);
    }

    /**
     * Get notice statistics for user
     */
    public NoticeStatistics getUserStatistics(Long userId) {
        List<Notice> allNotices = noticeRepository.findByUserId(userId);

        long total = allNotices.size();
        long pending = allNotices.stream().filter(n -> n.getStatus() == Notice.NoticeStatus.PENDING_REVIEW).count();
        long underReview = allNotices.stream().filter(n -> n.getStatus() == Notice.NoticeStatus.UNDER_REVIEW).count();
        long submitted = allNotices.stream().filter(n -> n.getStatus() == Notice.NoticeStatus.SUBMITTED).count();
        long resolved = allNotices.stream().filter(n -> n.getStatus() == Notice.NoticeStatus.RESOLVED).count();
        long escalated = allNotices.stream().filter(n -> n.getStatus() == Notice.NoticeStatus.ESCALATED).count();

        long criticalCount = allNotices.stream()
                .filter(n -> "CRITICAL".equals(n.getNoticeType().getSeverity()))
                .count();

        long dueIn7Days = allNotices.stream()
                .filter(n -> n.getDueDate() != null && 
                        n.getDueDate().isBefore(LocalDate.now().plusDays(8)) &&
                        n.getStatus() != Notice.NoticeStatus.SUBMITTED &&
                        n.getStatus() != Notice.NoticeStatus.RESOLVED)
                .count();

        return new NoticeStatistics(total, pending, underReview, submitted, resolved, 
                escalated, criticalCount, dueIn7Days);
    }

    /**
     * Statistics DTO
     */
    public record NoticeStatistics(
            long total,
            long pending,
            long underReview,
            long submitted,
            long resolved,
            long escalated,
            long critical,
            long dueIn7Days
    ) {}
}

