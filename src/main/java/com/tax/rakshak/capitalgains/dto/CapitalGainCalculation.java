package com.tax.rakshak.capitalgains.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Capital gain calculation for a single transaction/holding
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CapitalGainCalculation {

    private String tradingSymbol;
    private String isin;
    
    // Buy details
    private LocalDate buyDate;
    private Integer buyQuantity;
    private BigDecimal buyPrice;
    private BigDecimal buyAmount;
    private BigDecimal buyCharges;
    private BigDecimal totalCost;
    
    // Sell details
    private LocalDate sellDate;
    private Integer sellQuantity;
    private BigDecimal sellPrice;
    private BigDecimal sellAmount;
    private BigDecimal sellCharges;
    private BigDecimal totalSaleValue;
    
    // Holding period
    private Long holdingDays;
    private String holdingPeriod;
    private GainType gainType;
    
    // Grandfathering (for equity held before 31-Jan-2018)
    private Boolean isGrandfathered;
    private BigDecimal fmvOn31Jan2018;
    private BigDecimal grandfatheredCost;
    
    // Capital gain
    private BigDecimal capitalGain;
    private BigDecimal capitalLoss;
    
    // STT paid
    private BigDecimal sttPaid;
    private Boolean sttPaidOnPurchase;
    private Boolean sttPaidOnSale;
    
    // Tax calculation
    private BigDecimal taxableGain;
    private BigDecimal taxRate;
    private BigDecimal taxAmount;
    
    // Explanation
    private String calculation;

    public enum GainType {
        SHORT_TERM("Short Term Capital Gain"),
        LONG_TERM("Long Term Capital Gain");

        private final String description;

        GainType(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * Is this a gain or loss?
     */
    public boolean isGain() {
        return capitalGain != null && capitalGain.compareTo(BigDecimal.ZERO) > 0;
    }

    public boolean isLoss() {
        return capitalLoss != null && capitalLoss.compareTo(BigDecimal.ZERO) > 0;
    }
}

