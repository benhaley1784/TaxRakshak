package com.tax.rakshak.esop.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Complete ESOP/RSU tax calculation
 * Handles double taxation: at vest (salary) + at sale (capital gains)
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ESOPTaxCalculation {

    private String grantId;
    private String company;
    
    // Vesting details
    private LocalDate vestDate;
    private Integer units;
    private BigDecimal fmvAtVest;
    private BigDecimal exercisePrice;
    
    // First taxation: At vest (Perquisite/Salary income)
    private BigDecimal perquisiteValue;
    private BigDecimal perquisiteTaxRate;
    private BigDecimal perquisiteTax;
    private BigDecimal foreignTaxAtVest;
    
    // Sale details
    private LocalDate saleDate;
    private BigDecimal salePrice;
    private Long holdingDays;
    private String holdingPeriod;
    
    // Cost basis for capital gains = FMV at vest
    private BigDecimal costBasis;
    
    // Second taxation: At sale (Capital Gains)
    private Boolean isLongTerm;
    private BigDecimal capitalGain;
    private BigDecimal capitalGainsTaxRate;
    private BigDecimal capitalGainsTax;
    private BigDecimal foreignTaxAtSale;
    
    // Double taxation summary
    private BigDecimal totalGrossIncome;
    private BigDecimal totalIndianTax;
    private BigDecimal totalForeignTax;
    
    // Foreign tax credit (Form 67)
    private BigDecimal foreignTaxCreditAvailable;
    private BigDecimal foreignTaxCreditClaimed;
    
    // DTAA relief
    private Boolean dtaaApplicable;
    private String dtaaCountry;
    private BigDecimal dtaaRelief;
    
    // Net tax payable
    private BigDecimal netTaxPayable;
    
    // Explanation
    private String doubleTaxationExplanation;
    private String foreignTaxCreditExplanation;
}

