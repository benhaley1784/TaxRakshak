package com.tax.rakshak.capitalgains.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * Summary of all capital gains
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CapitalGainsSummary {

    private String financialYear;
    private String assessmentYear;

    // Total transactions
    private Integer totalBuyTransactions;
    private Integer totalSellTransactions;
    private BigDecimal totalTurnover;

    // STCG Summary
    private List<CapitalGainCalculation> stcgTransactions;
    private BigDecimal totalStcgGains;
    private BigDecimal totalStcgLosses;
    private BigDecimal netStcg;
    private BigDecimal stcgTax;

    // LTCG Summary
    private List<CapitalGainCalculation> ltcgTransactions;
    private BigDecimal totalLtcgGains;
    private BigDecimal totalLtcgLosses;
    private BigDecimal netLtcg;
    private BigDecimal ltcgExemption;
    private BigDecimal taxableLtcg;
    private BigDecimal ltcgTax;

    // Total summary
    private BigDecimal totalCapitalGains;
    private BigDecimal totalCapitalLosses;
    private BigDecimal netCapitalGains;
    private BigDecimal totalTax;

    // STT summary
    private BigDecimal totalSttPaid;

    // Grandfathering
    private Integer grandfatheredTransactions;
    private BigDecimal grandfatheringBenefit;

    // Recommendations
    private List<String> recommendations;
    private List<String> warnings;

    /**
     * Get STCG rate
     */
    public BigDecimal getStcgRate() {
        return new BigDecimal("15"); // 15% for equity
    }

    /**
     * Get LTCG rate
     */
    public BigDecimal getLtcgRate() {
        return new BigDecimal("12.5"); // 12.5% from FY 2024-25 (Budget 2024)
    }

    /**
     * Get LTCG exemption limit
     */
    public BigDecimal getLtcgExemptionLimit() {
        return new BigDecimal("125000"); // ₹1.25 lakh
    }
}

