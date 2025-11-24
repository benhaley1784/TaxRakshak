package com.tax.rakshak.esop.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Vesting event - First taxable event
 * Taxed as salary/perquisite income
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VestingEvent {

    private String grantId;
    private String company;
    
    private LocalDate vestDate;
    private Integer vestedUnits;
    
    // FMV at vest (critical for cost basis)
    private BigDecimal fmvPerShare;
    private String fmvCurrency;           // USD, INR, etc.
    private BigDecimal fmvInINR;
    private BigDecimal exchangeRate;
    
    // Exercise price (for options only, zero for RSUs)
    private BigDecimal exercisePrice;
    
    // Perquisite value = (FMV - Exercise Price) × Units
    private BigDecimal perquisiteValue;
    
    // Tax withheld at source (by employer)
    private BigDecimal taxWithheldIndia;
    private BigDecimal taxWithheldForeign;
    private String foreignTaxCountry;
    
    // Is this taxed in India?
    private Boolean taxableInIndia;
    
    /**
     * Calculate perquisite value
     */
    public BigDecimal calculatePerquisiteValue() {
        if (fmvInINR == null || vestedUnits == null) {
            return BigDecimal.ZERO;
        }
        
        BigDecimal exerciseAmount = exercisePrice != null ? 
                exercisePrice.multiply(new BigDecimal(vestedUnits)) : BigDecimal.ZERO;
        
        BigDecimal fmvAmount = fmvInINR.multiply(new BigDecimal(vestedUnits));
        
        return fmvAmount.subtract(exerciseAmount);
    }
}

