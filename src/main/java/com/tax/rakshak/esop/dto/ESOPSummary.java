package com.tax.rakshak.esop.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * Complete ESOP/RSU taxation summary
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ESOPSummary {

    private String financialYear;
    private String assessmentYear;
    
    // All transactions
    private List<ESOPTaxCalculation> allTransactions;
    
    // Vesting summary (Salary income)
    private Integer totalVestedUnits;
    private BigDecimal totalPerquisiteValue;
    private BigDecimal totalPerquisiteTax;
    private BigDecimal foreignTaxOnVesting;
    
    // Sale summary (Capital Gains)
    private Integer totalSoldUnits;
    private BigDecimal totalSaleProceeds;
    private BigDecimal totalCapitalGains;
    private BigDecimal stcgAmount;
    private BigDecimal ltcgAmount;
    private BigDecimal totalCapitalGainsTax;
    private BigDecimal foreignTaxOnSale;
    
    // Double taxation summary
    private BigDecimal totalGrossIncome;
    private BigDecimal totalIndianTaxLiability;
    private BigDecimal totalForeignTaxPaid;
    
    // Foreign tax credit
    private BigDecimal foreignTaxCreditAvailable;
    private BigDecimal foreignTaxCreditClaimed;
    
    // DTAA relief
    private Boolean dtaaApplicable;
    private String dtaaCountry;
    private BigDecimal dtaaRelief;
    
    // Net tax payable
    private BigDecimal netTaxPayable;
    
    // Company-wise summary
    private List<CompanyWiseSummary> companyWiseSummaries;
    
    // Form 67 data
    private Form67Data form67Data;
    
    // Recommendations
    private List<String> recommendations;
    private List<String> warnings;

    /**
     * Company-wise summary
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CompanyWiseSummary {
        private String company;
        private Integer vestedUnits;
        private Integer soldUnits;
        private BigDecimal perquisiteIncome;
        private BigDecimal capitalGains;
        private BigDecimal totalTax;
        private BigDecimal foreignTaxCredit;
    }
}

