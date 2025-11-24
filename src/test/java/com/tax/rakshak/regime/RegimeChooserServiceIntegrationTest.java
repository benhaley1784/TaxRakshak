package com.tax.rakshak.regime;

import com.tax.rakshak.regime.dto.RegimeComparisonResult;
import com.tax.rakshak.regime.dto.TaxCalculationInput;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for Regime Chooser Service
 */
@SpringBootTest
@ActiveProfiles("test")
@DisplayName("Regime Chooser - Integration Tests")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class RegimeChooserServiceIntegrationTest {

    @Autowired
    private RegimeChooserService regimeChooserService;

    @Test
    @Order(1)
    @DisplayName("Scenario 1: Low income with no deductions - New regime should win")
    void scenario1_LowIncomeNoDeductions() {
        TaxCalculationInput input = new TaxCalculationInput();
        input.setFinancialYear("2024-25");
        input.setGrossIncome(new BigDecimal("600000"));
        input.setSection80C(BigDecimal.ZERO);
        input.setSection80D(BigDecimal.ZERO);
        input.setStandardDeduction(new BigDecimal("50000"));

        RegimeComparisonResult result = regimeChooserService.compareRegimes(input);

        assertNotNull(result);
        assertEquals(TaxRegime.NEW, result.getRecommendation());
        assertTrue(result.getSavings().compareTo(BigDecimal.ZERO) > 0);
        System.out.println("✅ Scenario 1: New regime saves ₹" + result.getSavings());
    }

    @Test
    @Order(2)
    @DisplayName("Scenario 2: High income with max deductions - Old regime should win")
    void scenario2_HighIncomeMaxDeductions() {
        TaxCalculationInput input = new TaxCalculationInput();
        input.setFinancialYear("2024-25");
        input.setGrossIncome(new BigDecimal("1500000"));
        input.setSection80C(new BigDecimal("150000"));
        input.setSection80D(new BigDecimal("25000"));
        input.setSection80CCD1B(new BigDecimal("50000"));
        input.setHomeLoanInterest(new BigDecimal("200000"));
        input.setStandardDeduction(new BigDecimal("50000"));

        RegimeComparisonResult result = regimeChooserService.compareRegimes(input);

        assertNotNull(result);
        assertEquals(TaxRegime.OLD, result.getRecommendation());
        assertTrue(result.getSavings().compareTo(BigDecimal.ZERO) > 0);
        System.out.println("✅ Scenario 2: Old regime saves ₹" + result.getSavings());
    }

    @Test
    @Order(3)
    @DisplayName("Scenario 3: Middle income with moderate deductions")
    void scenario3_MiddleIncomeModerateDeductions() {
        TaxCalculationInput input = new TaxCalculationInput();
        input.setFinancialYear("2024-25");
        input.setGrossIncome(new BigDecimal("1000000"));
        input.setSection80C(new BigDecimal("80000"));
        input.setSection80D(new BigDecimal("15000"));
        input.setStandardDeduction(new BigDecimal("50000"));

        RegimeComparisonResult result = regimeChooserService.compareRegimes(input);

        assertNotNull(result);
        assertNotNull(result.getRecommendation());
        System.out.println("✅ Scenario 3: Recommended regime: " + result.getRecommendation());
        System.out.println("   Old regime tax: ₹" + result.getOldRegimeResult().getTotalTax());
        System.out.println("   New regime tax: ₹" + result.getNewRegimeResult().getTotalTax());
    }

    @Test
    @Order(4)
    @DisplayName("Scenario 4: Very high income (>₹50L) with surcharge")
    void scenario4_VeryHighIncomeWithSurcharge() {
        TaxCalculationInput input = new TaxCalculationInput();
        input.setFinancialYear("2024-25");
        input.setGrossIncome(new BigDecimal("6000000"));
        input.setSection80C(new BigDecimal("150000"));
        input.setSection80D(new BigDecimal("25000"));
        input.setStandardDeduction(new BigDecimal("50000"));

        RegimeComparisonResult result = regimeChooserService.compareRegimes(input);

        assertNotNull(result);
        // Both regimes will have surcharge
        assertTrue(result.getOldRegimeResult().getSurcharge().compareTo(BigDecimal.ZERO) > 0);
        System.out.println("✅ Scenario 4: Surcharge applied");
    }

    @Test
    @Order(5)
    @DisplayName("Scenario 5: Income below taxable limit")
    void scenario5_IncomeBelowTaxableLimit() {
        TaxCalculationInput input = new TaxCalculationInput();
        input.setFinancialYear("2024-25");
        input.setGrossIncome(new BigDecimal("250000"));
        input.setStandardDeduction(BigDecimal.ZERO);

        RegimeComparisonResult result = regimeChooserService.compareRegimes(input);

        assertNotNull(result);
        assertEquals(BigDecimal.ZERO, result.getOldRegimeResult().getTotalTax());
        assertEquals(BigDecimal.ZERO, result.getNewRegimeResult().getTotalTax());
        System.out.println("✅ Scenario 5: No tax for both regimes");
    }

    @Test
    @Order(6)
    @DisplayName("Scenario 6: Self-employed with home loan")
    void scenario6_SelfEmployedWithHomeLoan() {
        TaxCalculationInput input = new TaxCalculationInput();
        input.setFinancialYear("2024-25");
        input.setGrossIncome(new BigDecimal("1200000"));
        input.setSection80C(new BigDecimal("150000"));
        input.setHomeLoanInterest(new BigDecimal("200000"));
        input.setStandardDeduction(BigDecimal.ZERO); // Self-employed

        RegimeComparisonResult result = regimeChooserService.compareRegimes(input);

        assertNotNull(result);
        // Home loan interest is a significant deduction in old regime
        System.out.println("✅ Scenario 6: Home loan benefit: " + result.getRecommendation());
    }

    @Test
    @Order(7)
    @DisplayName("Scenario 7: Senior citizen")
    void scenario7_SeniorCitizen() {
        TaxCalculationInput input = new TaxCalculationInput();
        input.setFinancialYear("2024-25");
        input.setGrossIncome(new BigDecimal("800000"));
        input.setSection80D(new BigDecimal("50000")); // Senior citizen limit
        input.setIsSeniorCitizen(true);

        RegimeComparisonResult result = regimeChooserService.compareRegimes(input);

        assertNotNull(result);
        System.out.println("✅ Scenario 7: Senior citizen tax calculated");
    }

    @Test
    @Order(8)
    @DisplayName("Scenario 8: Employee with all possible deductions")
    void scenario8_AllDeductions() {
        TaxCalculationInput input = new TaxCalculationInput();
        input.setFinancialYear("2024-25");
        input.setGrossIncome(new BigDecimal("2000000"));
        input.setSection80C(new BigDecimal("150000"));
        input.setSection80CCD1B(new BigDecimal("50000"));
        input.setSection80D(new BigDecimal("25000"));
        input.setSection80E(new BigDecimal("50000"));
        input.setSection80G(new BigDecimal("10000"));
        input.setHomeLoanInterest(new BigDecimal("200000"));
        input.setStandardDeduction(new BigDecimal("50000"));

        RegimeComparisonResult result = regimeChooserService.compareRegimes(input);

        assertNotNull(result);
        BigDecimal totalDeductions = result.getOldRegimeResult().getTotalDeductions();
        assertTrue(totalDeductions.compareTo(new BigDecimal("400000")) > 0);
        System.out.println("✅ Scenario 8: Total deductions: ₹" + totalDeductions);
    }

    @Test
    @Order(9)
    @DisplayName("Scenario 9: Exact break-even point")
    void scenario9_BreakEvenPoint() {
        // Try to find income where both regimes are equal
        TaxCalculationInput input = new TaxCalculationInput();
        input.setFinancialYear("2024-25");
        input.setGrossIncome(new BigDecimal("750000"));
        input.setSection80C(new BigDecimal("50000"));
        input.setStandardDeduction(new BigDecimal("50000"));

        RegimeComparisonResult result = regimeChooserService.compareRegimes(input);

        assertNotNull(result);
        System.out.println("✅ Scenario 9: Difference: ₹" + result.getSavings().abs());
    }

    @Test
    @Order(10)
    @DisplayName("Scenario 10: Validate recommendation explanation")
    void scenario10_ValidateExplanation() {
        TaxCalculationInput input = new TaxCalculationInput();
        input.setFinancialYear("2024-25");
        input.setGrossIncome(new BigDecimal("1000000"));
        input.setSection80C(new BigDecimal("150000"));
        input.setSection80D(new BigDecimal("25000"));
        input.setStandardDeduction(new BigDecimal("50000"));

        RegimeComparisonResult result = regimeChooserService.compareRegimes(input);

        assertNotNull(result.getExplanation());
        assertFalse(result.getExplanation().isEmpty());
        System.out.println("✅ Scenario 10: " + result.getExplanation());
    }

    @Test
    @Order(11)
    @DisplayName("Performance test: Calculate 1000 scenarios")
    void performanceTest() {
        long startTime = System.currentTimeMillis();

        for (int i = 0; i < 1000; i++) {
            TaxCalculationInput input = new TaxCalculationInput();
            input.setFinancialYear("2024-25");
            input.setGrossIncome(new BigDecimal(500000 + i * 1000));
            input.setSection80C(new BigDecimal("100000"));
            
            regimeChooserService.compareRegimes(input);
        }

        long endTime = System.currentTimeMillis();
        long duration = endTime - startTime;

        System.out.println("✅ Performance: 1000 calculations in " + duration + "ms");
        assertTrue(duration < 5000, "Should complete in less than 5 seconds");
    }
}

