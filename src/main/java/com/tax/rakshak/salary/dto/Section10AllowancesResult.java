package com.tax.rakshak.salary.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * Result of Section 10 allowances calculation
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Section10AllowancesResult {

    private BigDecimal totalReceived;
    private BigDecimal totalExempt;
    private BigDecimal totalTaxable;

    private List<AllowanceBreakdown> allowanceBreakdowns;

    /**
     * Individual allowance breakdown
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AllowanceBreakdown {
        private String allowanceName;
        private String section;
        private BigDecimal received;
        private BigDecimal exempt;
        private BigDecimal taxable;
        private BigDecimal exemptionLimit;
        private String explanation;
    }

    /**
     * Get exemption percentage
     */
    public BigDecimal getExemptionPercentage() {
        if (totalReceived.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        return totalExempt.multiply(new BigDecimal("100"))
                .divide(totalReceived, 2, java.math.RoundingMode.HALF_UP);
    }
}

