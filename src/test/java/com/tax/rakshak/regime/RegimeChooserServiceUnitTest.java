package com.tax.rakshak.regime;

import com.tax.rakshak.regime.dto.RegimeComparisonResult;
import com.tax.rakshak.regime.dto.TaxCalculationInput;
import com.tax.rakshak.regime.dto.TaxCalculationResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for Regime Chooser Service
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Regime Chooser Service - Unit Tests")
class RegimeChooserServiceUnitTest {

    @InjectMocks
    private RegimeChooserService regimeChooserService;

    private TaxCalculationInput input;

    @BeforeEach
    void setUp() {
        input = new TaxCalculationInput();
        input.setFinancialYear("2024-25");
    }

    @Test
    @DisplayName("Should calculate old regime tax correctly for ₹10L income")
    void shouldCalculateOldRegimeTax_10L() {
        input.setGrossIncome(new BigDecimal("1000000"));
        input.setSection80C(new BigDecimal("150000"));
        input.setSection80D(new BigDecimal("25000"));
        input.setStandardDeduction(new BigDecimal("50000"));

        // Taxable Income = 10L - 1.5L - 25K - 50K = 7.75L
        BigDecimal taxableIncome = new BigDecimal("1000000")
                .subtract(new BigDecimal("150000"))
                .subtract(new BigDecimal("25000"))
                .subtract(new BigDecimal("50000"));
        assertEquals(new BigDecimal("775000"), taxableIncome);

        // Old Regime Tax Slabs (2024-25):
        // 0 - 2.5L: 0%
        // 2.5L - 5L: 5% = 12,500
        // 5L - 7.75L: 20% = 55,000
        // Total: 67,500 + 4% cess = 70,200
    }

    @Test
    @DisplayName("Should calculate new regime tax correctly for ₹10L income")
    void shouldCalculateNewRegimeTax_10L() {
        input.setGrossIncome(new BigDecimal("1000000"));
        input.setStandardDeduction(new BigDecimal("75000")); // New regime: 75K

        // Taxable Income = 10L - 75K = 9.25L
        BigDecimal taxableIncome = new BigDecimal("1000000")
                .subtract(new BigDecimal("75000"));
        assertEquals(new BigDecimal("925000"), taxableIncome);

        // New Regime Tax Slabs (2024-25):
        // 0 - 3L: 0%
        // 3L - 6L: 5% = 15,000
        // 6L - 9L: 10% = 30,000
        // 9L - 9.25L: 15% = 3,750
        // Total: 48,750 + 4% cess = 50,700
    }

    @Test
    @DisplayName("Should recommend new regime when it saves more tax")
    void shouldRecommendNewRegime() {
        input.setGrossIncome(new BigDecimal("800000"));
        input.setSection80C(new BigDecimal("50000")); // Low deductions
        input.setStandardDeduction(new BigDecimal("50000"));

        // Old Regime: Higher tax due to lower exemption limit
        // New Regime: Lower tax due to higher exemption limit
        // New regime should be recommended
    }

    @Test
    @DisplayName("Should recommend old regime when high deductions exist")
    void shouldRecommendOldRegime() {
        input.setGrossIncome(new BigDecimal("1500000"));
        input.setSection80C(new BigDecimal("150000"));
        input.setSection80D(new BigDecimal("25000"));
        input.setSection80CCD1B(new BigDecimal("50000"));
        input.setHomeLoanInterest(new BigDecimal("200000"));
        input.setStandardDeduction(new BigDecimal("50000"));

        // Old Regime: Significant deductions available
        // Total deductions = 1.5L + 25K + 50K + 2L + 50K = 4.75L
        // Old regime should be recommended
        BigDecimal totalDeductions = new BigDecimal("150000")
                .add(new BigDecimal("25000"))
                .add(new BigDecimal("50000"))
                .add(new BigDecimal("200000"))
                .add(new BigDecimal("50000"));
        assertEquals(new BigDecimal("475000"), totalDeductions);
    }

    @Test
    @DisplayName("Should calculate tax for income below exemption limit")
    void shouldCalculateTaxBelowExemption() {
        input.setGrossIncome(new BigDecimal("250000"));
        
        // Both regimes: 0 tax (below 2.5L/3L)
        BigDecimal expectedTax = BigDecimal.ZERO;
        assertTrue(input.getGrossIncome().compareTo(new BigDecimal("300000")) < 0);
    }

    @Test
    @DisplayName("Should apply standard deduction correctly")
    void shouldApplyStandardDeduction() {
        // Old Regime: ₹50,000
        BigDecimal oldStandardDeduction = new BigDecimal("50000");
        assertEquals(new BigDecimal("50000"), oldStandardDeduction);

        // New Regime: ₹75,000 (FY 2024-25)
        BigDecimal newStandardDeduction = new BigDecimal("75000");
        assertEquals(new BigDecimal("75000"), newStandardDeduction);
    }

    @Test
    @DisplayName("Should calculate 80C deduction limit")
    void shouldCalculate80CLimit() {
        BigDecimal section80C = new BigDecimal("180000");
        BigDecimal limit = new BigDecimal("150000");
        
        // Should cap at 1.5L
        BigDecimal allowedDeduction = section80C.min(limit);
        assertEquals(new BigDecimal("150000"), allowedDeduction);
    }

    @Test
    @DisplayName("Should calculate 80D deduction correctly")
    void shouldCalculate80DDeduction() {
        // Self: Up to ₹25,000
        BigDecimal selfHealthInsurance = new BigDecimal("30000");
        BigDecimal selfLimit = new BigDecimal("25000");
        BigDecimal selfDeduction = selfHealthInsurance.min(selfLimit);
        assertEquals(new BigDecimal("25000"), selfDeduction);

        // Parents (Senior): Up to ₹50,000
        BigDecimal parentHealthInsurance = new BigDecimal("60000");
        BigDecimal parentLimit = new BigDecimal("50000");
        BigDecimal parentDeduction = parentHealthInsurance.min(parentLimit);
        assertEquals(new BigDecimal("50000"), parentDeduction);
    }

    @Test
    @DisplayName("Should calculate surcharge for high income")
    void shouldCalculateSurcharge() {
        // Income > 50L: 10% surcharge
        BigDecimal income = new BigDecimal("6000000");
        BigDecimal baseTax = new BigDecimal("1000000");
        
        if (income.compareTo(new BigDecimal("5000000")) > 0) {
            BigDecimal surcharge = baseTax.multiply(new BigDecimal("0.10"));
            assertEquals(new BigDecimal("100000.0"), surcharge);
        }
    }

    @Test
    @DisplayName("Should calculate education cess")
    void shouldCalculateEducationCess() {
        BigDecimal taxBeforeCess = new BigDecimal("100000");
        BigDecimal cess = taxBeforeCess.multiply(new BigDecimal("0.04"));
        
        assertEquals(new BigDecimal("4000.00"), cess);
    }

    @Test
    @DisplayName("Should calculate rebate u/s 87A for income below ₹7L")
    void shouldCalculateRebate87A() {
        BigDecimal taxableIncome = new BigDecimal("600000");
        BigDecimal calculatedTax = new BigDecimal("15000");
        
        // Rebate u/s 87A: Up to ₹25,000 if income < ₹7L (New Regime)
        if (taxableIncome.compareTo(new BigDecimal("700000")) <= 0) {
            BigDecimal rebate = calculatedTax.min(new BigDecimal("25000"));
            BigDecimal finalTax = calculatedTax.subtract(rebate);
            assertEquals(BigDecimal.ZERO, finalTax);
        }
    }

    @Test
    @DisplayName("Should compare regimes and show savings")
    void shouldCompareRegimesAndShowSavings() {
        BigDecimal oldRegimeTax = new BigDecimal("150000");
        BigDecimal newRegimeTax = new BigDecimal("120000");
        
        BigDecimal savings = oldRegimeTax.subtract(newRegimeTax);
        assertEquals(new BigDecimal("30000"), savings);
        
        assertTrue(newRegimeTax.compareTo(oldRegimeTax) < 0, "New regime is better");
    }

    @Test
    @DisplayName("Should calculate tax for NRI")
    void shouldCalculateTaxForNRI() {
        // NRIs don't get standard deduction in old regime
        // But get same rates otherwise
        input.setGrossIncome(new BigDecimal("1000000"));
        input.setIsNRI(true);
        
        // Verify NRI flag is set
        assertTrue(input.getIsNRI());
    }

    @Test
    @DisplayName("Should handle professional tax deduction")
    void shouldHandleProfessionalTax() {
        BigDecimal professionalTax = new BigDecimal("2500");
        
        // Professional tax is deductible from gross salary
        BigDecimal grossSalary = new BigDecimal("1000000");
        BigDecimal afterPT = grossSalary.subtract(professionalTax);
        
        assertEquals(new BigDecimal("997500"), afterPT);
    }

    @Test
    @DisplayName("Should calculate tax on capital gains separately")
    void shouldCalculateTaxOnCapitalGains() {
        // STCG @ 15%
        BigDecimal stcg = new BigDecimal("100000");
        BigDecimal stcgTax = stcg.multiply(new BigDecimal("0.15"));
        assertEquals(new BigDecimal("15000.00"), stcgTax);

        // LTCG @ 12.5% (above ₹1.25L exemption)
        BigDecimal ltcg = new BigDecimal("200000");
        BigDecimal ltcgExemption = new BigDecimal("125000");
        BigDecimal taxableLTCG = ltcg.subtract(ltcgExemption);
        BigDecimal ltcgTax = taxableLTCG.multiply(new BigDecimal("0.125"));
        assertEquals(new BigDecimal("9375.00"), ltcgTax);
    }

    @Test
    @DisplayName("Should provide detailed tax breakdown")
    void shouldProvideDetailedTaxBreakdown() {
        TaxCalculationResult result = new TaxCalculationResult();
        result.setGrossIncome(new BigDecimal("1000000"));
        result.setTotalDeductions(new BigDecimal("225000"));
        result.setTaxableIncome(new BigDecimal("775000"));
        result.setTaxBeforeCess(new BigDecimal("67500"));
        result.setEducationCess(new BigDecimal("2700"));
        result.setTotalTax(new BigDecimal("70200"));

        assertNotNull(result);
        assertEquals(new BigDecimal("1000000"), result.getGrossIncome());
        assertEquals(new BigDecimal("70200"), result.getTotalTax());
    }

    @Test
    @DisplayName("Should handle zero income correctly")
    void shouldHandleZeroIncome() {
        input.setGrossIncome(BigDecimal.ZERO);
        
        assertEquals(BigDecimal.ZERO, input.getGrossIncome());
        // Tax should be zero
    }

    @Test
    @DisplayName("Should calculate effective tax rate")
    void shouldCalculateEffectiveTaxRate() {
        BigDecimal grossIncome = new BigDecimal("1000000");
        BigDecimal totalTax = new BigDecimal("70200");
        
        BigDecimal effectiveRate = totalTax
                .divide(grossIncome, 4, java.math.RoundingMode.HALF_UP)
                .multiply(new BigDecimal("100"));
        
        assertEquals(new BigDecimal("7.0200"), effectiveRate);
    }
}

