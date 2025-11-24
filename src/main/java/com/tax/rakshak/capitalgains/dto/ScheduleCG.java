package com.tax.rakshak.capitalgains.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * ITR Schedule CG - Capital Gains schedule
 * For Short Term and Other Capital Gains
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ScheduleCG {

    private String assessmentYear;

    // Short Term Capital Gains (Section 111A - Equity)
    private List<ShortTermGain> shortTermGains;
    private BigDecimal totalStcg;
    private BigDecimal stcgTaxRate;                  // 15%
    private BigDecimal stcgTax;

    // Long Term Capital Gains (Section 112A - from Schedule 112A)
    private BigDecimal ltcgFrom112A;
    private BigDecimal ltcgTaxFrom112A;

    // Set off of losses
    private BigDecimal currentYearStcgLoss;
    private BigDecimal currentYearLtcgLoss;
    private BigDecimal broughtForwardStcgLoss;
    private BigDecimal broughtForwardLtcgLoss;
    private BigDecimal lossSetOff;

    // Net capital gains
    private BigDecimal netStcg;
    private BigDecimal netLtcg;
    private BigDecimal totalCapitalGains;
    private BigDecimal totalCapitalGainsTax;

    /**
     * Short term gain entry
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ShortTermGain {
        private String nameOfAsset;
        private String isin;
        private String dateOfAcquisition;
        private String dateOfSale;
        private BigDecimal saleValue;
        private BigDecimal costOfAcquisition;
        private BigDecimal expenses;
        private BigDecimal stcg;
        private Boolean sttPaid;
    }
}

