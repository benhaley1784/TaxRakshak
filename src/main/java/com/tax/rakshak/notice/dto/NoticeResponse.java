package com.tax.rakshak.notice.dto;

import com.tax.rakshak.notice.Notice;
import com.tax.rakshak.notice.NoticeType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * DTO for notice response
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NoticeResponse {

    private Long id;
    private Long documentId;
    
    // Notice identification
    private String din;
    private String noticeNumber;
    private String assessmentYear;
    private NoticeType noticeType;
    private String section;
    private String subject;
    
    // Dates
    private LocalDate noticeDate;
    private LocalDate dueDate;
    private Integer daysToRespond;
    
    // Status
    private Notice.NoticeStatus status;
    private String severity;
    
    // Financial details
    private BigDecimal demandAmount;
    private BigDecimal penaltyAmount;
    private BigDecimal interestAmount;
    private BigDecimal totalAmount;
    
    // Response details
    private String suggestedResponse;
    private String responseGuidelines;
    private String requiredDocuments;
    private String preFilledReplyJson;
    
    // Processing metadata
    private Double extractionConfidence;
    private String parsingNotes;
    
    // User response
    private LocalDate userResponseDate;
    private String responseAcknowledgementNumber;
    
    // Audit
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    /**
     * Convert Notice entity to Response DTO
     */
    public static NoticeResponse fromEntity(Notice notice) {
        return NoticeResponse.builder()
                .id(notice.getId())
                .documentId(notice.getDocumentId())
                .din(notice.getDin())
                .noticeNumber(notice.getNoticeNumber())
                .assessmentYear(notice.getAssessmentYear())
                .noticeType(notice.getNoticeType())
                .section(notice.getSection())
                .subject(notice.getSubject())
                .noticeDate(notice.getNoticeDate())
                .dueDate(notice.getDueDate())
                .daysToRespond(notice.getDaysToRespond())
                .status(notice.getStatus())
                .severity(notice.getNoticeType() != null ? notice.getNoticeType().getSeverity() : null)
                .demandAmount(notice.getDemandAmount())
                .penaltyAmount(notice.getPenaltyAmount())
                .interestAmount(notice.getInterestAmount())
                .totalAmount(notice.getTotalAmount())
                .suggestedResponse(notice.getSuggestedResponse())
                .responseGuidelines(notice.getResponseGuidelines())
                .requiredDocuments(notice.getRequiredDocuments())
                .preFilledReplyJson(notice.getPreFilledReplyJson())
                .extractionConfidence(notice.getExtractionConfidence())
                .parsingNotes(notice.getParsingNotes())
                .userResponseDate(notice.getUserResponseDate())
                .responseAcknowledgementNumber(notice.getResponseAcknowledgementNumber())
                .createdAt(notice.getCreatedDate())
                .updatedAt(notice.getLastModifiedDate())
                .build();
    }
}

