package com.tax.rakshak.esop.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * Form 67 - Foreign Tax Credit
 * Required to claim credit for tax paid in foreign country
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Form67Data {

    private String assessmentYear;
    private String taxpayerPAN;
    private String taxpayerName;
    
    // Foreign country details
    private String countryName;
    private String countryCode;
    private String taxIdentificationNumber;  // Foreign TIN
    
    // DTAA details
    private Boolean dtaaApplicable;
    private String dtaaArticle;
    
    // Income details
    private List<ForeignIncomeDetail> foreignIncomes;
    
    // Tax credit summary
    private BigDecimal totalForeignIncome;
    private BigDecimal totalForeignTaxPaid;
    private BigDecimal totalForeignTaxRelief;
    private BigDecimal totalIndianTaxOnForeignIncome;
    private BigDecimal foreignTaxCreditAllowed;  // Lower of foreign tax or Indian tax
    
    /**
     * Foreign income detail for Form 67
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ForeignIncomeDetail {
        private String natureOfIncome;           // Salary, Capital Gains, etc.
        private String taxPayerStatus;           // Resident, Non-resident
        private BigDecimal foreignIncomeAmount;
        private BigDecimal foreignTaxPaid;
        private BigDecimal foreignTaxWithheld;
        private String taxPaymentProof;          // Form W-2, 1099, etc.
        private BigDecimal indianTaxRate;
        private BigDecimal indianTaxOnIncome;
        private BigDecimal reliefAllowed;
    }
}

