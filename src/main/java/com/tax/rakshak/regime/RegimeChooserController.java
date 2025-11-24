package com.tax.rakshak.regime;

import com.tax.rakshak.common.response.BaseResponse;
import com.tax.rakshak.regime.dto.RegimeComparisonResult;
import com.tax.rakshak.regime.dto.TaxCalculationInput;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * Controller for tax regime comparison and recommendation
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/tax/regime")
@RequiredArgsConstructor
public class RegimeChooserController {

    private final RegimeChooserService regimeChooserService;

    /**
     * Compare both tax regimes and get recommendation
     * POST /api/v1/tax/regime/compare
     */
    @PostMapping("/compare")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<BaseResponse<RegimeComparisonResult>> compareRegimes(
            @Valid @RequestBody TaxCalculationInput input) {

        log.info("Tax regime comparison request for FY: {}", input.getFinancialYear());

        RegimeComparisonResult result = regimeChooserService.compareRegimes(input);

        String message = String.format(
                "%s is recommended. You'll save ₹%,d per year!",
                result.getRecommendedRegime().getDescription(),
                result.getSavings().longValue()
        );

        return ResponseEntity.ok(BaseResponse.success(result, message));
    }

    /**
     * Get quick recommendation (minimal input)
     * POST /api/v1/tax/regime/quick-check
     */
    @PostMapping("/quick-check")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<BaseResponse<QuickRecommendation>> quickCheck(
            @Valid @RequestBody QuickCheckInput input) {

        log.info("Quick regime check for salary: {}, deductions: {}", 
                input.getGrossSalary(), input.getTotalDeductions());

        // Create full input with minimal data
        TaxCalculationInput fullInput = TaxCalculationInput.builder()
                .financialYear("2023-24")
                .grossSalary(input.getGrossSalary())
                .deduction80C(input.getTotalDeductions())
                .build();

        RegimeComparisonResult result = regimeChooserService.compareRegimes(fullInput);

        QuickRecommendation recommendation = QuickRecommendation.builder()
                .recommendedRegime(result.getRecommendedRegime())
                .savings(result.getSavings())
                .monthlySavings(result.getMonthlySavings())
                .oldRegimeTax(result.getOldRegimeResult().getFinalTaxLiability())
                .newRegimeTax(result.getNewRegimeResult().getFinalTaxLiability())
                .recommendation(result.getRecommendation())
                .build();

        return ResponseEntity.ok(BaseResponse.success(
                recommendation,
                "Quick regime check completed"
        ));
    }

    /**
     * Quick check input DTO
     */
    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class QuickCheckInput {
        @jakarta.validation.constraints.NotNull
        @jakarta.validation.constraints.Min(0)
        private java.math.BigDecimal grossSalary;

        private java.math.BigDecimal totalDeductions;
    }

    /**
     * Quick recommendation DTO
     */
    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class QuickRecommendation {
        private TaxRegime recommendedRegime;
        private java.math.BigDecimal savings;
        private java.math.BigDecimal monthlySavings;
        private java.math.BigDecimal oldRegimeTax;
        private java.math.BigDecimal newRegimeTax;
        private String recommendation;
    }
}

