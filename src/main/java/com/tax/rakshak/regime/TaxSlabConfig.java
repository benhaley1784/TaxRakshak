package com.tax.rakshak.regime;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Tax slab configuration for different regimes and years
 */
@Component
public class TaxSlabConfig {

    /**
     * Get old regime tax slabs for a financial year
     */
    public List<TaxSlab> getOldRegimeSlabs(String financialYear) {
        List<TaxSlab> slabs = new ArrayList<>();
        
        // Old regime slabs (FY 2020-21 onwards)
        slabs.add(new TaxSlab(BigDecimal.ZERO, new BigDecimal("250000"), BigDecimal.valueOf(0)));
        slabs.add(new TaxSlab(new BigDecimal("250000"), new BigDecimal("500000"), BigDecimal.valueOf(5)));
        slabs.add(new TaxSlab(new BigDecimal("500000"), new BigDecimal("1000000"), BigDecimal.valueOf(20)));
        slabs.add(new TaxSlab(new BigDecimal("1000000"), null, BigDecimal.valueOf(30.00)));
        
        return slabs;
    }

    /**
     * Get new regime tax slabs for a financial year
     */
    public List<TaxSlab> getNewRegimeSlabs(String financialYear) {
        List<TaxSlab> slabs = new ArrayList<>();
        
        // New regime slabs (FY 2023-24 onwards - Budget 2023)
        slabs.add(new TaxSlab(BigDecimal.ZERO, new BigDecimal("300000"), BigDecimal.valueOf(0)));
        slabs.add(new TaxSlab(new BigDecimal("300000"), new BigDecimal("600000"), BigDecimal.valueOf(5)));
        slabs.add(new TaxSlab(new BigDecimal("600000"), new BigDecimal("900000"), BigDecimal.valueOf(10)));
        slabs.add(new TaxSlab(new BigDecimal("900000"), new BigDecimal("1200000"), BigDecimal.valueOf(15)));
        slabs.add(new TaxSlab(new BigDecimal("1200000"), new BigDecimal("1500000"), BigDecimal.valueOf(20)));
        slabs.add(new TaxSlab(new BigDecimal("1500000"), null, BigDecimal.valueOf(30)));
        
        return slabs;
    }

    /**
     * Get rebate under Section 87A
     */
    public BigDecimal getRebateU87A(TaxRegime regime, String financialYear) {
        // FY 2023-24 onwards: ₹7 lakh limit, ₹25,000 rebate for new regime
        if (regime == TaxRegime.NEW_REGIME) {
            return new BigDecimal("25000");
        } else {
            // Old regime: ₹5 lakh limit, ₹12,500 rebate
            return new BigDecimal("12500");
        }
    }

    /**
     * Get rebate income limit
     */
    public BigDecimal getRebateIncomeLimit(TaxRegime regime, String financialYear) {
        if (regime == TaxRegime.NEW_REGIME) {
            return new BigDecimal("700000"); // ₹7 lakh
        } else {
            return new BigDecimal("500000"); // ₹5 lakh
        }
    }

    /**
     * Get standard deduction amount
     */
    public BigDecimal getStandardDeduction(TaxRegime regime, String financialYear) {
        // FY 2023-24: ₹50,000 for both regimes
        return new BigDecimal("50000");
    }

    /**
     * Health and Education Cess rate
     */
    public BigDecimal getCessRate() {
        return new BigDecimal("4"); // 4%
    }

    /**
     * Surcharge rates based on income
     */
    public BigDecimal getSurchargeRate(BigDecimal taxableIncome) {
        if (taxableIncome.compareTo(new BigDecimal("10000000")) > 0) {
            return new BigDecimal("25"); // 25% for income > ₹1 crore
        } else if (taxableIncome.compareTo(new BigDecimal("5000000")) > 0) {
            return new BigDecimal("10"); // 10% for income > ₹50 lakh
        }
        return BigDecimal.ZERO;
    }

    /**
     * Tax slab class
     */
    public static class TaxSlab {
        private final BigDecimal from;
        private final BigDecimal to;
        private final BigDecimal rate;

        public TaxSlab(BigDecimal from, BigDecimal to, BigDecimal rate) {
            this.from = from;
            this.to = to;
            this.rate = rate;
        }

        public BigDecimal getFrom() {
            return from;
        }

        public BigDecimal getTo() {
            return to;
        }

        public BigDecimal getRate() {
            return rate;
        }

        public boolean isInSlab(BigDecimal income) {
            if (to == null) {
                return income.compareTo(from) > 0;
            }
            return income.compareTo(from) > 0 && income.compareTo(to) <= 0;
        }

        public BigDecimal getTaxableAmountInSlab(BigDecimal income) {
            if (to == null) {
                return income.subtract(from).max(BigDecimal.ZERO);
            }
            return income.min(to).subtract(from).max(BigDecimal.ZERO);
        }
    }
}

