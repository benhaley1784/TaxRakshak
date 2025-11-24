package com.tax.rakshak.notice;

import com.tax.rakshak.audit.Auditable;
import com.tax.rakshak.document.DocumentType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Entity for storing IT Notice details
 */
@Entity
@Table(name = "notices")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class Notice extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false)
    private Long documentId;

    // Notice identification
    @Column(unique = true, length = 50)
    private String din;  // Document Identification Number

    @Column(length = 100)
    private String noticeNumber;

    @Column(length = 20)
    private String assessmentYear;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private NoticeType noticeType;

    @Column(length = 50)
    private String section;

    // Notice details
    @Column(columnDefinition = "TEXT")
    private String subject;

    @Column(columnDefinition = "TEXT")
    private String extractedText;

    private LocalDate noticeDate;

    private LocalDate dueDate;

    private Integer daysToRespond;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private NoticeStatus status;

    // Financial details (if applicable)
    private BigDecimal demandAmount;

    private BigDecimal penaltyAmount;

    private BigDecimal interestAmount;

    private BigDecimal totalAmount;

    // Response details
    @Column(columnDefinition = "TEXT")
    private String suggestedResponse;

    @Column(columnDefinition = "TEXT")
    private String responseGuidelines;

    @Column(columnDefinition = "TEXT")
    private String requiredDocuments;

    @Column(columnDefinition = "TEXT")
    private String preFilledReplyJson;

    // Processing metadata
    private Double extractionConfidence;

    @Column(columnDefinition = "TEXT")
    private String parsingNotes;

    @Column(columnDefinition = "TEXT")
    private String errorDetails;

    // User response tracking
    private LocalDate userResponseDate;

    @Column(columnDefinition = "TEXT")
    private String userResponse;

    @Column(length = 50)
    private String responseAcknowledgementNumber;

    public enum NoticeStatus {
        PENDING_REVIEW,      // Just extracted, user hasn't reviewed
        UNDER_REVIEW,        // User is reviewing
        RESPONSE_PREPARED,   // Response drafted
        SUBMITTED,           // Response submitted to IT department
        RESOLVED,            // Issue resolved
        ESCALATED,           // Needs professional help
        CLOSED               // Notice closed/withdrawn
    }
}

