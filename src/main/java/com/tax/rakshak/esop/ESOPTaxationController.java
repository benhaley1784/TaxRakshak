package com.tax.rakshak.esop;

import com.tax.rakshak.common.response.BaseResponse;
import com.tax.rakshak.esop.dto.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * Controller for ESOP/RSU taxation
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/esop")
@RequiredArgsConstructor
public class ESOPTaxationController {

    private final ESOPTaxationService esopTaxationService;

    /**
     * Calculate ESOP/RSU tax
     * POST /api/v1/esop/calculate
     */
    @PostMapping("/calculate")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<BaseResponse<ESOPSummary>> calculateESOPTax(
            @RequestBody CalculateRequest request) {

        log.info("ESOP tax calculation request for FY: {}", request.getFinancialYear());

        ESOPSummary summary = esopTaxationService.calculateESOPTax(
                request.getVestingEvents(),
                request.getSaleEvents(),
                request.getMarginalTaxRate(),
                request.getFinancialYear()
        );

        String message = String.format(
                "ESOP tax calculated. Total: ₹%,d (Perquisite: ₹%,d, Capital Gains: ₹%,d, Foreign Tax Credit: ₹%,d)",
                summary.getNetTaxPayable().longValue(),
                summary.getTotalPerquisiteTax().longValue(),
                summary.getTotalCapitalGainsTax().longValue(),
                summary.getForeignTaxCreditClaimed().longValue()
        );

        return ResponseEntity.ok(BaseResponse.success(summary, message));
    }

    /**
     * Generate Form 67 (Foreign Tax Credit)
     * POST /api/v1/esop/form67
     */
    @PostMapping("/form67")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<BaseResponse<Form67Data>> generateForm67(
            @RequestBody ESOPSummary summary) {

        log.info("Generating Form 67 for AY: {}", summary.getAssessmentYear());

        return ResponseEntity.ok(BaseResponse.success(
                summary.getForm67Data(),
                "Form 67 generated successfully"
        ));
    }

    /**
     * Calculate request DTO
     */
    @lombok.Data
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class CalculateRequest {
        private List<VestingEvent> vestingEvents;
        private List<SaleEvent> saleEvents;
        private BigDecimal marginalTaxRate;  // User's tax bracket (30%, 20%, etc.)
        private String financialYear;
    }
}

