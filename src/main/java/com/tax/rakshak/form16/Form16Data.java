package com.tax.rakshak.form16;

import com.tax.rakshak.document.Document;
import com.tax.rakshak.user.User;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entity for storing parsed Form-16 data
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(
    name = "form16_data",
    indexes = {
        @Index(name = "idx_form16_user_id", columnList = "user_id"),
        @Index(name = "idx_form16_document_id", columnList = "document_id"),
        @Index(name = "idx_form16_assessment_year", columnList = "assessment_year"),
        @Index(name = "idx_form16_parsing_status", columnList = "parsing_status")
    }
)
@EntityListeners(AuditingEntityListener.class)
public class Form16Data {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "document_id", nullable = false, unique = true)
    private Document document;

    // Part A - Deductor Details
    @Column(name = "employer_tan", length = 20)
    private String employerTan;

    @Column(name = "employer_name", length = 255)
    private String employerName;

    @Column(name = "employer_pan", length = 20)
    private String employerPan;

    @Column(name = "employer_address", length = 500)
    private String employerAddress;

    // Part A - Employee Details
    @Column(name = "employee_pan", length = 20)
    private String employeePan;

    @Column(name = "employee_name", length = 255)
    private String employeeName;

    @Column(name = "assessment_year", length = 10)
    private String assessmentYear;

    @Column(name = "financial_year", length = 10)
    private String financialYear;

    // Part B - Salary Details (Section 192)
    @Column(name = "gross_salary", precision = 15, scale = 2)
    private BigDecimal grossSalary;

    @Column(name = "allowances_not_exempt", precision = 15, scale = 2)
    private BigDecimal allowancesNotExempt;

    @Column(name = "value_of_perquisites", precision = 15, scale = 2)
    private BigDecimal valueOfPerquisites;

    @Column(name = "profit_lieu_of_salary", precision = 15, scale = 2)
    private BigDecimal profitLieuOfSalary;

    @Column(name = "total_salary_15", precision = 15, scale = 2)
    private BigDecimal totalSalary15;

    // Exemptions under Section 10
    @Column(name = "exemption_10_hra", precision = 15, scale = 2)
    private BigDecimal exemption10Hra;

    @Column(name = "exemption_10_lta", precision = 15, scale = 2)
    private BigDecimal exemption10Lta;

    @Column(name = "exemption_10_other", precision = 15, scale = 2)
    private BigDecimal exemption10Other;

    @Column(name = "total_exemptions_10", precision = 15, scale = 2)
    private BigDecimal totalExemptions10;

    // Deductions under Chapter VI-A
    @Column(name = "deduction_80c", precision = 15, scale = 2)
    private BigDecimal deduction80c;

    @Column(name = "deduction_80ccc", precision = 15, scale = 2)
    private BigDecimal deduction80ccc;

    @Column(name = "deduction_80ccd1", precision = 15, scale = 2)
    private BigDecimal deduction80ccd1;

    @Column(name = "deduction_80ccd1b", precision = 15, scale = 2)
    private BigDecimal deduction80ccd1b;

    @Column(name = "deduction_80ccd2", precision = 15, scale = 2)
    private BigDecimal deduction80ccd2;

    @Column(name = "deduction_80d", precision = 15, scale = 2)
    private BigDecimal deduction80d;

    @Column(name = "deduction_80dd", precision = 15, scale = 2)
    private BigDecimal deduction80dd;

    @Column(name = "deduction_80ddb", precision = 15, scale = 2)
    private BigDecimal deduction80ddb;

    @Column(name = "deduction_80e", precision = 15, scale = 2)
    private BigDecimal deduction80e;

    @Column(name = "deduction_80ee", precision = 15, scale = 2)
    private BigDecimal deduction80ee;

    @Column(name = "deduction_80eea", precision = 15, scale = 2)
    private BigDecimal deduction80eea;

    @Column(name = "deduction_80eeb", precision = 15, scale = 2)
    private BigDecimal deduction80eeb;

    @Column(name = "deduction_80g", precision = 15, scale = 2)
    private BigDecimal deduction80g;

    @Column(name = "deduction_80gg", precision = 15, scale = 2)
    private BigDecimal deduction80gg;

    @Column(name = "deduction_80gga", precision = 15, scale = 2)
    private BigDecimal deduction80gga;

    @Column(name = "deduction_80ggc", precision = 15, scale = 2)
    private BigDecimal deduction80ggc;

    @Column(name = "deduction_80ttb", precision = 15, scale = 2)
    private BigDecimal deduction80ttb;

    @Column(name = "deduction_80u", precision = 15, scale = 2)
    private BigDecimal deduction80u;

    @Column(name = "total_deductions_chapter_via", precision = 15, scale = 2)
    private BigDecimal totalDeductionsChapterVia;

    // Income Tax Computation
    @Column(name = "taxable_salary", precision = 15, scale = 2)
    private BigDecimal taxableSalary;

    @Column(name = "income_from_house_property", precision = 15, scale = 2)
    private BigDecimal incomeFromHouseProperty;

    @Column(name = "income_from_other_sources", precision = 15, scale = 2)
    private BigDecimal incomeFromOtherSources;

    @Column(name = "gross_total_income", precision = 15, scale = 2)
    private BigDecimal grossTotalIncome;

    @Column(name = "income_after_deductions", precision = 15, scale = 2)
    private BigDecimal incomeAfterDeductions;

    // Tax Details
    @Column(name = "tax_on_total_income", precision = 15, scale = 2)
    private BigDecimal taxOnTotalIncome;

    @Column(name = "surcharge", precision = 15, scale = 2)
    private BigDecimal surcharge;

    @Column(name = "health_education_cess", precision = 15, scale = 2)
    private BigDecimal healthEducationCess;

    @Column(name = "total_tax_payable", precision = 15, scale = 2)
    private BigDecimal totalTaxPayable;

    @Column(name = "relief_under_89", precision = 15, scale = 2)
    private BigDecimal reliefUnder89;

    @Column(name = "net_tax_payable", precision = 15, scale = 2)
    private BigDecimal netTaxPayable;

    // TDS Details
    @Column(name = "tds_deducted_yearly", precision = 15, scale = 2)
    private BigDecimal tdsDeductedYearly;

    @Column(name = "tds_quarter1", precision = 15, scale = 2)
    private BigDecimal tdsQuarter1;

    @Column(name = "tds_quarter2", precision = 15, scale = 2)
    private BigDecimal tdsQuarter2;

    @Column(name = "tds_quarter3", precision = 15, scale = 2)
    private BigDecimal tdsQuarter3;

    @Column(name = "tds_quarter4", precision = 15, scale = 2)
    private BigDecimal tdsQuarter4;

    // Tax Regime
    @Column(name = "tax_regime", length = 20)
    private String taxRegime; // OLD or NEW

    @Column(name = "standard_deduction", precision = 15, scale = 2)
    private BigDecimal standardDeduction;

    @Column(name = "professional_tax", precision = 15, scale = 2)
    private BigDecimal professionalTax;

    // Parsing Metadata
    @Column(name = "parsing_status", length = 20)
    @Builder.Default
    private String parsingStatus = "PENDING"; // PENDING, SUCCESS, PARTIAL, FAILED

    @Column(name = "parsing_method", length = 50)
    private String parsingMethod; // PDFBOX, TABULA, OCR, HYBRID

    @Column(name = "confidence_score", precision = 5, scale = 2)
    private BigDecimal confidenceScore;

    @Column(name = "parsing_logs", columnDefinition = "TEXT")
    private String parsingLogs;

    @Column(name = "parsing_errors", columnDefinition = "TEXT")
    private String parsingErrors;

    @Column(name = "parsing_warnings", columnDefinition = "TEXT")
    private String parsingWarnings;

    @Column(name = "fields_extracted")
    private Integer fieldsExtracted;

    @Column(name = "fields_failed")
    private Integer fieldsFailed;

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

    /**
     * Check if parsing was successful
     */
    public boolean isParsingSuccessful() {
        return "SUCCESS".equals(parsingStatus);
    }

    /**
     * Check if parsing is complete
     */
    public boolean isParsingComplete() {
        return parsingStatus != null && !parsingStatus.equals("PENDING");
    }
}

