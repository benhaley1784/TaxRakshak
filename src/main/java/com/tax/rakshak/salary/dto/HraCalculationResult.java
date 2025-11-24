package com.tax.rakshak.salary.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * Result of HRA exemption calculation
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HraCalculationResult {

    private BigDecimal hraReceived;
    private BigDecimal exemptHra;
    private BigDecimal taxableHra;

    // Three conditions for HRA exemption
    private BigDecimal actualHraReceived;
    private BigDecimal rentPaidMinus10Percent;
    private BigDecimal percentageOfBasic;

    private String cityType;
    private String explanation;
    private List<String> calculationSteps;

    /**
     * Get exemption percentage
     */
    public BigDecimal getExemptionPercentage() {
        if (hraReceived.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        return exemptHra.multiply(new BigDecimal("100"))
                .divide(hraReceived, 2, java.math.RoundingMode.HALF_UP);
    }
}

