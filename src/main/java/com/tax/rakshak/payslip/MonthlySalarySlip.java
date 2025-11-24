package com.tax.rakshak.payslip;

import com.tax.rakshak.document.Document;
import com.tax.rakshak.user.User;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Entity for storing monthly salary slip data
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(
    name = "monthly_salary_slips",
    indexes = {
        @Index(name = "idx_salary_slip_user_id", columnList = "user_id"),
        @Index(name = "idx_salary_slip_document_id", columnList = "document_id"),
        @Index(name = "idx_salary_slip_month_year", columnList = "month,year"),
        @Index(name = "idx_salary_slip_company", columnList = "company_name"),
        @Index(name = "idx_salary_slip_parsing_status", columnList = "parsing_status")
    },
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_user_month_year", columnNames = {"user_id", "month", "year"})
    }
)
@EntityListeners(AuditingEntityListener.class)
public class MonthlySalarySlip {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "document_id", nullable = false)
    private Document document;

    // Payslip Period
    @Column(name = "month", nullable = false)
    private Integer month; // 1-12

    @Column(name = "year", nullable = false)
    private Integer year;

    @Column(name = "pay_period_start")
    private LocalDate payPeriodStart;

    @Column(name = "pay_period_end")
    private LocalDate payPeriodEnd;

    @Column(name = "payment_date")
    private LocalDate paymentDate;

    // Employee Details
    @Column(name = "employee_id", length = 50)
    private String employeeId;

    @Column(name = "employee_name", length = 255)
    private String employeeName;

    @Column(name = "employee_pan", length = 20)
    private String employeePan;

    @Column(name = "designation", length = 255)
    private String designation;

    @Column(name = "department", length = 255)
    private String department;

    @Column(name = "bank_account_number", length = 50)
    private String bankAccountNumber;

    @Column(name = "uan", length = 20)
    private String uan; // Universal Account Number (PF)

    // Company Details
    @Column(name = "company_name", length = 255)
    private String companyName;

    @Column(name = "company_template")
    @Enumerated(EnumType.STRING)
    private PayslipTemplate companyTemplate;

    // Earnings - Fixed Components
    @Column(name = "basic_salary", precision = 15, scale = 2)
    private BigDecimal basicSalary;

    @Column(name = "hra", precision = 15, scale = 2)
    private BigDecimal hra; // House Rent Allowance

    @Column(name = "special_allowance", precision = 15, scale = 2)
    private BigDecimal specialAllowance;

    @Column(name = "conveyance_allowance", precision = 15, scale = 2)
    private BigDecimal conveyanceAllowance;

    @Column(name = "medical_allowance", precision = 15, scale = 2)
    private BigDecimal medicalAllowance;

    @Column(name = "lta", precision = 15, scale = 2)
    private BigDecimal lta; // Leave Travel Allowance

    @Column(name = "other_allowances", precision = 15, scale = 2)
    private BigDecimal otherAllowances;

    // Earnings - Variable Components
    @Column(name = "bonus", precision = 15, scale = 2)
    private BigDecimal bonus;

    @Column(name = "performance_bonus", precision = 15, scale = 2)
    private BigDecimal performanceBonus;

    @Column(name = "overtime", precision = 15, scale = 2)
    private BigDecimal overtime;

    @Column(name = "arrears", precision = 15, scale = 2)
    private BigDecimal arrears;

    @Column(name = "reimbursements", precision = 15, scale = 2)
    private BigDecimal reimbursements;

    @Column(name = "gross_earnings", precision = 15, scale = 2)
    private BigDecimal grossEarnings;

    // Deductions
    @Column(name = "epf_employee", precision = 15, scale = 2)
    private BigDecimal epfEmployee; // Employee PF Contribution

    @Column(name = "epf_employer", precision = 15, scale = 2)
    private BigDecimal epfEmployer; // Employer PF Contribution

    @Column(name = "eps", precision = 15, scale = 2)
    private BigDecimal eps; // Employee Pension Scheme

    @Column(name = "professional_tax", precision = 15, scale = 2)
    private BigDecimal professionalTax;

    @Column(name = "tds", precision = 15, scale = 2)
    private BigDecimal tds; // Tax Deducted at Source

    @Column(name = "esi", precision = 15, scale = 2)
    private BigDecimal esi; // Employee State Insurance

    @Column(name = "insurance", precision = 15, scale = 2)
    private BigDecimal insurance;

    @Column(name = "loan_recovery", precision = 15, scale = 2)
    private BigDecimal loanRecovery;

    @Column(name = "other_deductions", precision = 15, scale = 2)
    private BigDecimal otherDeductions;

    @Column(name = "total_deductions", precision = 15, scale = 2)
    private BigDecimal totalDeductions;

    // Net Pay
    @Column(name = "net_pay", precision = 15, scale = 2)
    private BigDecimal netPay;

    @Column(name = "net_pay_words", length = 500)
    private String netPayWords; // Amount in words

    // Year-to-Date (YTD) - Optional
    @Column(name = "ytd_gross", precision = 15, scale = 2)
    private BigDecimal ytdGross;

    @Column(name = "ytd_deductions", precision = 15, scale = 2)
    private BigDecimal ytdDeductions;

    @Column(name = "ytd_net_pay", precision = 15, scale = 2)
    private BigDecimal ytdNetPay;

    @Column(name = "ytd_tds", precision = 15, scale = 2)
    private BigDecimal ytdTds;

    // Working Days
    @Column(name = "total_working_days")
    private Integer totalWorkingDays;

    @Column(name = "days_worked")
    private Integer daysWorked;

    @Column(name = "leave_days")
    private Integer leaveDays;

    @Column(name = "lop_days")
    private Integer lopDays; // Loss of Pay

    // Parsing Metadata
    @Column(name = "parsing_status", length = 20)
    @Builder.Default
    private String parsingStatus = "PENDING"; // PENDING, SUCCESS, PARTIAL, FAILED

    @Column(name = "parsing_method", length = 50)
    private String parsingMethod; // COORDINATE, REGEX, HYBRID, OCR

    @Column(name = "overall_confidence", precision = 5, scale = 2)
    private BigDecimal overallConfidence;

    // Field-level confidence scores (JSON stored as TEXT)
    @Column(name = "field_confidence_scores", columnDefinition = "TEXT")
    private String fieldConfidenceScores; // JSON: {"basicSalary": 0.95, "hra": 0.90, ...}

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

    /**
     * Get month-year string
     */
    public String getMonthYearString() {
        if (month != null && year != null) {
            String[] monthNames = {"", "Jan", "Feb", "Mar", "Apr", "May", "Jun", 
                                   "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};
            return monthNames[month] + "-" + year;
        }
        return null;
    }
}

