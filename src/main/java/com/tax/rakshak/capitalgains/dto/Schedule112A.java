package com.tax.rakshak.capitalgains.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * ITR Schedule 112A - Long Term Capital Gains on Equity
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Schedule112A {

    private String assessmentYear;

    // Part A - Details of Capital Assets
    private List<AssetDetail> assetDetails;

    // Part B - Computation of Long Term Capital Gains
    private BigDecimal fullValueOfConsideration;      // Sale value
    private BigDecimal deductions;                    // Expenses on sale
    private BigDecimal balanceA;                      // A - deductions
    private BigDecimal costOfAcquisition;            // Purchase cost
    private BigDecimal costOfImprovement;            // NIL for equity
    private BigDecimal costOfAcquisitionIndexed;     // Same as cost (no indexation for equity)
    private BigDecimal costOfImprovementIndexed;     // NIL
    private BigDecimal totalCost;                    // Cost + improvement
    private BigDecimal longTermCapitalGain;          // Balance A - total cost

    // Part C - Deduction under Section 54/54F/54EC
    private BigDecimal deductionU54;                 // Investment in residential property
    private BigDecimal deductionU54EC;               // Investment in bonds (max ₹50L)
    private BigDecimal deductionU54F;                // Investment for non-house owners
    private BigDecimal totalDeductions;

    // Part D - Net Long Term Capital Gain
    private BigDecimal netLongTermCapitalGain;

    // Part E - Exemption under Section 112A
    private BigDecimal exemptionLimit;               // ₹1,25,000
    private BigDecimal exemptionAvailed;
    private BigDecimal taxableGain;

    // Part F - Tax calculation
    private BigDecimal taxRate;                      // 12.5%
    private BigDecimal taxAmount;

    /**
     * Asset detail for Schedule 112A
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AssetDetail {
        private String nameOfAsset;
        private String isin;
        private String dateOfAcquisition;
        private String dateOfSale;
        private BigDecimal saleValue;
        private BigDecimal costOfAcquisition;
        private Boolean isGrandfathered;
        private BigDecimal fmvOn31Jan2018;
        private BigDecimal capitalGain;
    }
}

