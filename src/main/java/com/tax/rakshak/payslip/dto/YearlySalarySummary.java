package com.tax.rakshak.payslip.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * DTO for yearly salary summary
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class YearlySalarySummary {
    
    private Integer year;
    private Integer totalMonths;
    private List<Integer> monthsAvailable;
    
    // Totals
    private BigDecimal totalGrossEarnings;
    private BigDecimal totalBasicSalary;
    private BigDecimal totalHra;
    private BigDecimal totalSpecialAllowance;
    private BigDecimal totalBonus;
    
    // Total Deductions
    private BigDecimal totalEpfEmployee;
    private BigDecimal totalProfessionalTax;
    private BigDecimal totalTds;
    private BigDecimal totalDeductions;
    
    // Net Pay
    private BigDecimal totalNetPay;
    
    // Averages
    private BigDecimal avgMonthlyGross;
    private BigDecimal avgMonthlyNet;
    
    // Parsing Summary
    private Integer successfulMonths;
    private Integer partialMonths;
    private Integer failedMonths;
}

