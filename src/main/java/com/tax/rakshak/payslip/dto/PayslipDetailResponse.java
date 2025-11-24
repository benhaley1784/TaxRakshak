package com.tax.rakshak.payslip.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * DTO for detailed payslip data response
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PayslipDetailResponse {
    
    private Long id;
    private Long documentId;
    
    // Period
    private Integer month;
    private Integer year;
    private String monthYearString;
    private LocalDate payPeriodStart;
    private LocalDate payPeriodEnd;
    private LocalDate paymentDate;
    
    // Employee Details
    private String employeeId;
    private String employeeName;
    private String employeePan;
    private String designation;
    private String department;
    private String uan;
    
    // Company Details
    private String companyName;
    private String companyTemplate;
    
    // Earnings - Fixed
    private BigDecimal basicSalary;
    private BigDecimal hra;
    private BigDecimal specialAllowance;
    private BigDecimal conveyanceAllowance;
    private BigDecimal medicalAllowance;
    private BigDecimal lta;
    private BigDecimal otherAllowances;
    
    // Earnings - Variable
    private BigDecimal bonus;
    private BigDecimal performanceBonus;
    private BigDecimal overtime;
    private BigDecimal arrears;
    private BigDecimal reimbursements;
    private BigDecimal grossEarnings;
    
    // Deductions
    private BigDecimal epfEmployee;
    private BigDecimal epfEmployer;
    private BigDecimal eps;
    private BigDecimal professionalTax;
    private BigDecimal tds;
    private BigDecimal esi;
    private BigDecimal insurance;
    private BigDecimal loanRecovery;
    private BigDecimal otherDeductions;
    private BigDecimal totalDeductions;
    
    // Net Pay
    private BigDecimal netPay;
    private String netPayWords;
    
    // Year-to-Date
    private BigDecimal ytdGross;
    private BigDecimal ytdDeductions;
    private BigDecimal ytdNetPay;
    private BigDecimal ytdTds;
    
    // Working Days
    private Integer totalWorkingDays;
    private Integer daysWorked;
    private Integer leaveDays;
    private Integer lopDays;
    
    // Metadata
    private String parsingStatus;
    private String parsingMethod;
    private BigDecimal overallConfidence;
    private Map<String, Double> fieldConfidenceScores;
    private Integer fieldsExtracted;
    private Integer fieldsFailed;
    private Boolean isVerified;
    private LocalDateTime parsedAt;
    private LocalDateTime createdDate;
}

