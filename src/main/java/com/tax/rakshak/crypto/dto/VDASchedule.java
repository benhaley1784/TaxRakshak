package com.tax.rakshak.crypto.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * ITR Schedule VDA (Virtual Digital Assets)
 * For reporting cryptocurrency transactions
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VDASchedule {

    private String assessmentYear;

    // Part A - Details of VDA transactions
    private List<VDATransactionDetail> transactionDetails;

    // Part B - Summary of VDA income
    private BigDecimal totalSaleConsideration;
    private BigDecimal totalCostOfAcquisition;
    private BigDecimal totalGains;
    private BigDecimal totalLosses;

    // Part C - Taxable income from VDA (Section 115BBH)
    private BigDecimal taxableIncome;         // Only gains, NO loss set-off
    private BigDecimal nonDeductibleLosses;   // Losses that cannot be set off

    // Part D - TDS details (Section 194S)
    private BigDecimal tdsByExchange;         // 1% TDS deducted by exchange
    private List<TDSDetail> tdsDetails;

    // Part E - Tax computation
    private BigDecimal taxRate;               // 30%
    private BigDecimal taxBeforeTDS;
    private BigDecimal tdsCredit;
    private BigDecimal netTaxPayable;

    // Part F - Important notes
    private List<String> importantNotes;

    /**
     * VDA transaction detail for ITR
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class VDATransactionDetail {
        private String nameOfVDA;
        private String dateOfAcquisition;
        private String dateOfTransfer;
        private BigDecimal saleConsideration;
        private BigDecimal costOfAcquisition;
        private BigDecimal gainOrLoss;
        private Boolean isGain;
        private String remarks;
    }

    /**
     * TDS detail
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TDSDetail {
        private String deductorName;        // Exchange name
        private String deductorTAN;
        private String financialYear;
        private BigDecimal tdsAmount;
        private String certificateNumber;
    }
}

