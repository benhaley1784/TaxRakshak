package com.tax.rakshak.form16.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * DTO for detailed Form16 data response
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Form16DetailResponse {
    
    private Long id;
    private Long documentId;
    
    // Part A
    private String employerTan;
    private String employerName;
    private String employerPan;
    private String employeePan;
    private String employeeName;
    private String assessmentYear;
    private String financialYear;
    
    // Part B - Salary
    private BigDecimal grossSalary;
    private BigDecimal standardDeduction;
    private BigDecimal professionalTax;
    
    // Section 10 Exemptions
    private BigDecimal exemption10Hra;
    private BigDecimal exemption10Lta;
    private BigDecimal totalExemptions10;
    
    // Chapter VI-A Deductions
    private Map<String, BigDecimal> deductionsChapterVia;
    private BigDecimal totalDeductionsChapterVia;
    
    // Tax Computation
    private BigDecimal taxableSalary;
    private BigDecimal taxOnTotalIncome;
    private BigDecimal surcharge;
    private BigDecimal healthEducationCess;
    private BigDecimal totalTaxPayable;
    
    // TDS
    private BigDecimal tdsDeductedYearly;
    private Map<Integer, BigDecimal> tdsQuarterly;
    
    // Metadata
    private String parsingStatus;
    private String parsingMethod;
    private BigDecimal confidenceScore;
    private Integer fieldsExtracted;
    private Integer fieldsFailed;
    private Boolean isVerified;
    private LocalDateTime parsedAt;
    private LocalDateTime createdDate;
}

