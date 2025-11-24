package com.tax.rakshak.payslip.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * DTO for Payslip parsing response
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PayslipParseResponse {
    
    private Long salarySlipId;
    private Long documentId;
    
    // Period
    private Integer month;
    private Integer year;
    private String monthYearString; // e.g., "Jan-2024"
    
    // Employee
    private String employeeId;
    private String employeeName;
    private String companyName;
    private String companyTemplate;
    
    // Key Amounts
    private BigDecimal basicSalary;
    private BigDecimal hra;
    private BigDecimal specialAllowance;
    private BigDecimal grossEarnings;
    private BigDecimal epfEmployee;
    private BigDecimal professionalTax;
    private BigDecimal tds;
    private BigDecimal totalDeductions;
    private BigDecimal netPay;
    
    // Parsing Metadata
    private String parsingStatus;
    private String parsingMethod;
    private BigDecimal overallConfidence;
    private Integer fieldsExtracted;
    private Integer fieldsFailed;
    private LocalDateTime parsedAt;
    private String message;
    
    // Field-level confidence scores
    private Map<String, Double> fieldConfidenceScores;
}

