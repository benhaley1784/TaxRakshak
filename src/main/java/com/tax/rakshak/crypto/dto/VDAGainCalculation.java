package com.tax.rakshak.crypto.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * VDA (Crypto) Gain/Loss Calculation
 * Important: Losses CANNOT be set off under Section 115BBH
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VDAGainCalculation {

    private String cryptocurrency;
    
    // Buy details
    private LocalDateTime buyDate;
    private BigDecimal buyQuantity;
    private BigDecimal buyPrice;
    private BigDecimal buyAmount;
    private BigDecimal buyFees;
    private BigDecimal totalCost;
    
    // Sell details
    private LocalDateTime sellDate;
    private BigDecimal sellQuantity;
    private BigDecimal sellPrice;
    private BigDecimal sellAmount;
    private BigDecimal sellFees;
    private BigDecimal totalSaleValue;
    
    // TDS
    private BigDecimal tdsDeducted;
    
    // Gain/Loss calculation
    private BigDecimal gain;
    private BigDecimal loss;
    
    // Tax calculation (30% flat - Section 115BBH)
    private BigDecimal taxRate;           // 30%
    private BigDecimal taxableGain;       // Only gains are taxable
    private BigDecimal taxAmount;
    
    // Important note
    private String lossNote;
    
    // Explanation
    private String calculation;

    /**
     * Is this a gain?
     */
    public boolean isGain() {
        return gain != null && gain.compareTo(BigDecimal.ZERO) > 0;
    }

    /**
     * Is this a loss?
     */
    public boolean isLoss() {
        return loss != null && loss.compareTo(BigDecimal.ZERO) > 0;
    }
}

