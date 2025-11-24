package com.tax.rakshak.summary;

import com.tax.rakshak.common.response.BaseResponse;
import com.tax.rakshak.summary.dto.TaxSummaryResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * Controller for Tax Summary
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/tax-summary")
@RequiredArgsConstructor
public class TaxSummaryController {

    private final TaxSummaryService taxSummaryService;
    private final TaxSummaryPdfService taxSummaryPdfService;

    /**
     * Get tax summary as JSON
     * POST /api/v1/tax-summary
     */
    @PostMapping
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<BaseResponse<TaxSummaryResponse>> getTaxSummary(
            @RequestBody TaxSummaryService.TaxSummaryInput input) {

        log.info("Tax summary request for AY: {}", input.getAssessmentYear());

        TaxSummaryResponse summary = taxSummaryService.generateTaxSummary(input);

        String message = String.format(
                "Tax Summary: Total Income %s, Tax %s, %s %s",
                formatAmount(summary.getIncomeSummary().getGrossTotalIncome()),
                formatAmount(summary.getTaxComputation().getTotalTaxLiability()),
                summary.getRefundDemand().getStatus(),
                formatAmount(summary.getRefundDemand().getAmount())
        );

        return ResponseEntity.ok(BaseResponse.success(summary, message));
    }

    /**
     * Download tax summary as PDF
     * POST /api/v1/tax-summary/pdf
     */
    @PostMapping("/pdf")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<byte[]> downloadPdfSummary(
            @RequestBody TaxSummaryService.TaxSummaryInput input) {

        log.info("PDF summary request for AY: {}", input.getAssessmentYear());

        // Generate summary
        TaxSummaryResponse summary = taxSummaryService.generateTaxSummary(input);

        // Generate PDF
        byte[] pdfBytes = taxSummaryPdfService.generatePdf(summary);

        String filename = String.format("Tax_Summary_%s_%s.pdf",
                input.getPan(),
                input.getAssessmentYear().replace("-", ""));

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, 
                        "attachment; filename=" + filename)
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdfBytes);
    }

    /**
     * Get only savings suggestions
     * POST /api/v1/tax-summary/suggestions
     */
    @PostMapping("/suggestions")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<BaseResponse<java.util.List<TaxSummaryResponse.SavingsSuggestion>>> getSavingsSuggestions(
            @RequestBody TaxSummaryService.TaxSummaryInput input) {

        log.info("Savings suggestions request");

        TaxSummaryResponse summary = taxSummaryService.generateTaxSummary(input);

        return ResponseEntity.ok(BaseResponse.success(
                summary.getSavingsSuggestions(),
                String.format("Found %d tax saving opportunities", 
                        summary.getSavingsSuggestions().size())
        ));
    }

    /**
     * Quick summary (minimal data)
     * POST /api/v1/tax-summary/quick
     */
    @PostMapping("/quick")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<BaseResponse<QuickSummary>> getQuickSummary(
            @RequestBody TaxSummaryService.TaxSummaryInput input) {

        log.info("Quick summary request");

        TaxSummaryResponse summary = taxSummaryService.generateTaxSummary(input);

        QuickSummary quick = new QuickSummary(
                summary.getPersonalDetails().getName(),
                summary.getPersonalDetails().getPan(),
                formatAmount(summary.getIncomeSummary().getGrossTotalIncome()),
                formatAmount(summary.getTaxComputation().getTotalTaxLiability()),
                summary.getRefundDemand().getStatus(),
                formatAmount(summary.getRefundDemand().getAmount()),
                summary.getTaxComputation().getEffectiveTaxRate()
        );

        return ResponseEntity.ok(BaseResponse.success(quick, "Quick summary generated"));
    }

    private String formatAmount(java.math.BigDecimal amount) {
        if (amount == null) return "₹0";
        return String.format("₹%,d", amount.setScale(0, java.math.RoundingMode.HALF_UP).longValue());
    }

    /**
     * Quick summary DTO
     */
    @lombok.Data
    @lombok.AllArgsConstructor
    public static class QuickSummary {
        private String name;
        private String pan;
        private String totalIncome;
        private String totalTax;
        private String refundOrDemand;
        private String refundOrDemandAmount;
        private String effectiveTaxRate;
    }
}

