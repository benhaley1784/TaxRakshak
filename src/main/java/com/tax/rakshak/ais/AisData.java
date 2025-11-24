package com.tax.rakshak.ais;

import com.tax.rakshak.document.Document;
import com.tax.rakshak.user.User;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entity for storing Annual Information Statement (AIS) / Tax Information Statement (TIS) data
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(
    name = "ais_data",
    indexes = {
        @Index(name = "idx_ais_user_id", columnList = "user_id"),
        @Index(name = "idx_ais_document_id", columnList = "document_id"),
        @Index(name = "idx_ais_assessment_year", columnList = "assessment_year"),
        @Index(name = "idx_ais_financial_year", columnList = "financial_year"),
        @Index(name = "idx_ais_parsing_status", columnList = "parsing_status")
    }
)
@EntityListeners(AuditingEntityListener.class)
public class AisData {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "document_id")
    private Document document;

    // Period
    @Column(name = "financial_year", length = 10)
    private String financialYear; // e.g., "2023-2024"

    @Column(name = "assessment_year", length = 10)
    private String assessmentYear; // e.g., "2024-2025"

    // Taxpayer Details
    @Column(name = "pan", length = 20)
    private String pan;

    @Column(name = "taxpayer_name", length = 255)
    private String taxpayerName;

    @Column(name = "mobile_number", length = 15)
    private String mobileNumber;

    @Column(name = "email_id", length = 255)
    private String emailId;

    @Column(name = "dob")
    private String dob; // Date of Birth

    @Column(name = "address", length = 500)
    private String address;

    // Source Type
    @Column(name = "source_type", length = 10)
    @Enumerated(EnumType.STRING)
    private AisSourceType sourceType; // JSON or PDF

    @Column(name = "ais_version", length = 20)
    private String aisVersion; // Schema version (e.g., "2025-26")

    // Summary Totals
    @Column(name = "total_tds", precision = 15, scale = 2)
    private BigDecimal totalTds;

    @Column(name = "total_tcs", precision = 15, scale = 2)
    private BigDecimal totalTcs;

    @Column(name = "total_salary_income", precision = 15, scale = 2)
    private BigDecimal totalSalaryIncome;

    @Column(name = "total_interest_income", precision = 15, scale = 2)
    private BigDecimal totalInterestIncome;

    @Column(name = "total_dividend_income", precision = 15, scale = 2)
    private BigDecimal totalDividendIncome;

    @Column(name = "total_capital_gains", precision = 15, scale = 2)
    private BigDecimal totalCapitalGains;

    @Column(name = "total_other_income", precision = 15, scale = 2)
    private BigDecimal totalOtherIncome;

    @Column(name = "total_sft_count")
    private Integer totalSftCount;

    // VDA (Virtual Digital Assets) - New in 2025-26
    @Column(name = "total_vda_income", precision = 15, scale = 2)
    private BigDecimal totalVdaIncome;

    @Column(name = "total_vda_tds", precision = 15, scale = 2)
    private BigDecimal totalVdaTds;

    // Related Entities (One-to-Many)
    @OneToMany(mappedBy = "aisData", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<AisTdsEntry> tdsEntries = new ArrayList<>();

    @OneToMany(mappedBy = "aisData", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<AisTcsEntry> tcsEntries = new ArrayList<>();

    @OneToMany(mappedBy = "aisData", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<AisSftEntry> sftEntries = new ArrayList<>();

    @OneToMany(mappedBy = "aisData", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<AisCapitalGains> capitalGainsEntries = new ArrayList<>();

    @OneToMany(mappedBy = "aisData", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<AisInterestIncome> interestIncomeEntries = new ArrayList<>();

    @OneToMany(mappedBy = "aisData", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<AisDividendIncome> dividendIncomeEntries = new ArrayList<>();

    @OneToMany(mappedBy = "aisData", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<AisVdaEntry> vdaEntries = new ArrayList<>(); // New for 2025-26

    // Parsing Metadata
    @Column(name = "parsing_status", length = 20)
    @Builder.Default
    private String parsingStatus = "PENDING"; // PENDING, SUCCESS, PARTIAL, FAILED

    @Column(name = "parsing_method", length = 50)
    private String parsingMethod; // JSON, PDF, HYBRID

    @Column(name = "confidence_score", precision = 5, scale = 2)
    private BigDecimal confidenceScore;

    @Column(name = "parsing_logs", columnDefinition = "TEXT")
    private String parsingLogs;

    @Column(name = "parsing_errors", columnDefinition = "TEXT")
    private String parsingErrors;

    @Column(name = "parsing_warnings", columnDefinition = "TEXT")
    private String parsingWarnings;

    @Column(name = "sections_extracted")
    private Integer sectionsExtracted;

    @Column(name = "sections_failed")
    private Integer sectionsFailed;

    @Column(name = "is_verified")
    @Builder.Default
    private Boolean isVerified = false;

    @CreatedDate
    @Column(name = "created_date", nullable = false, updatable = false)
    private LocalDateTime createdDate;

    @LastModifiedDate
    @Column(name = "last_modified_date")
    private LocalDateTime lastModifiedDate;

    @Column(name = "parsed_at")
    private LocalDateTime parsedAt;

    // Helper methods
    public void addTdsEntry(AisTdsEntry entry) {
        tdsEntries.add(entry);
        // Bidirectional relationship - setAisData() is generated by Lombok @Data
        if (entry.getAisData() != this) {
            entry.setAisData(this);
        }
    }

    public void addTcsEntry(AisTcsEntry entry) {
        tcsEntries.add(entry);
        if (entry.getAisData() != this) {
            entry.setAisData(this);
        }
    }

    public void addSftEntry(AisSftEntry entry) {
        sftEntries.add(entry);
        if (entry.getAisData() != this) {
            entry.setAisData(this);
        }
    }

    public void addCapitalGains(AisCapitalGains entry) {
        capitalGainsEntries.add(entry);
        if (entry.getAisData() != this) {
            entry.setAisData(this);
        }
    }

    public void addInterestIncome(AisInterestIncome entry) {
        interestIncomeEntries.add(entry);
        if (entry.getAisData() != this) {
            entry.setAisData(this);
        }
    }

    public void addDividendIncome(AisDividendIncome entry) {
        dividendIncomeEntries.add(entry);
        entry.setAisData(this);
    }

    public void addVdaEntry(AisVdaEntry entry) {
        vdaEntries.add(entry);
        entry.setAisData(this);
    }

    public boolean isParsingSuccessful() {
        return "SUCCESS".equals(parsingStatus);
    }

    public boolean isParsingComplete() {
        return parsingStatus != null && !parsingStatus.equals("PENDING");
    }
}

