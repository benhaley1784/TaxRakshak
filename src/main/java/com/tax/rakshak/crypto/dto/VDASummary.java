package com.tax.rakshak.crypto.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * Summary of all VDA (Crypto) transactions
 * Taxation: 30% flat tax on gains (Section 115BBH)
 * NO loss set-off allowed
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VDASummary {

    private String financialYear;
    private String assessmentYear;

    // Total transactions
    private Integer totalBuyTransactions;
    private Integer totalSellTransactions;
    private BigDecimal totalTurnover;

    // Gains and Losses
    private List<VDAGainCalculation> allTransactions;
    private List<VDAGainCalculation> profitableTransactions;
    private List<VDAGainCalculation> lossTransactions;
    
    private BigDecimal totalGains;
    private BigDecimal totalLosses;
    
    // CRITICAL: Losses cannot be set off
    private BigDecimal taxableGains;      // = totalGains (losses NOT deductible)
    private BigDecimal nonDeductibleLosses; // Losses that cannot be used
    
    // Tax calculation (30% flat)
    private BigDecimal taxRate;           // 30%
    private BigDecimal taxOnGains;
    
    // TDS summary (1% on transfer)
    private BigDecimal totalTdsDeducted;
    
    // Net tax payable
    private BigDecimal grossTaxLiability;
    private BigDecimal netTaxPayable;     // After TDS credit
    
    // Crypto-wise summary
    private List<CryptoWiseSummary> cryptoWiseSummaries;
    
    // Important warnings
    private List<String> warnings;
    private List<String> recommendations;

    /**
     * Crypto-wise summary
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CryptoWiseSummary {
        private String cryptocurrency;
        private Integer transactions;
        private BigDecimal totalGains;
        private BigDecimal totalLosses;
        private BigDecimal taxableGains;
        private BigDecimal tax;
    }

    /**
     * Get effective tax rate (including TDS)
     */
    public BigDecimal getEffectiveTaxRate() {
        if (taxableGains.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        return netTaxPayable.multiply(new BigDecimal("100"))
                .divide(taxableGains, 2, java.math.RoundingMode.HALF_UP);
    }
}

