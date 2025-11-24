package com.tax.rakshak.crypto;

import com.tax.rakshak.common.response.BaseResponse;
import com.tax.rakshak.crypto.dto.VDASummary;
import com.tax.rakshak.crypto.dto.VDASchedule;
import com.tax.rakshak.crypto.dto.VDATransaction;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * Controller for VDA (Cryptocurrency) tax calculations
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/crypto-vda")
@RequiredArgsConstructor
public class CryptoVDAController {

    private final CryptoExchangeParser exchangeParser;
    private final CryptoVDAService cryptoVDAService;

    /**
     * Upload exchange statement and calculate VDA gains
     * POST /api/v1/crypto-vda/upload
     */
    @PostMapping("/upload")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<BaseResponse<VDASummary>> uploadExchangeStatement(
            @RequestParam("file") MultipartFile file,
            @RequestParam("exchange") String exchange,
            @RequestParam("financialYear") String financialYear) {

        log.info("VDA calculation request: exchange={}, FY={}", exchange, financialYear);

        try {
            // Parse exchange statement
            List<VDATransaction> transactions = exchangeParser.parseStatement(file, exchange);

            // Calculate VDA gains
            VDASummary summary = cryptoVDAService.calculateVDAGains(transactions, financialYear);

            String message = String.format(
                    "VDA gains calculated. Tax: ₹%,d @ 30%% (Gains: ₹%,d, Non-deductible losses: ₹%,d)",
                    summary.getNetTaxPayable().longValue(),
                    summary.getTotalGains().longValue(),
                    summary.getNonDeductibleLosses().longValue()
            );

            return ResponseEntity.ok(BaseResponse.success(summary, message));

        } catch (Exception e) {
            log.error("Error processing exchange statement", e);
            return ResponseEntity.badRequest()
                    .body(BaseResponse.error("Failed to process exchange statement: " + e.getMessage()));
        }
    }

    /**
     * Generate VDA Schedule for ITR
     * POST /api/v1/crypto-vda/schedule
     */
    @PostMapping("/schedule")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<BaseResponse<VDASchedule>> generateVDASchedule(
            @RequestBody VDASummary summary) {

        log.info("Generating VDA Schedule for AY: {}", summary.getAssessmentYear());

        VDASchedule schedule = cryptoVDAService.generateVDASchedule(summary);

        return ResponseEntity.ok(BaseResponse.success(
                schedule,
                "VDA Schedule generated successfully"
        ));
    }

    /**
     * Calculate VDA gains from transactions
     * POST /api/v1/crypto-vda/calculate
     */
    @PostMapping("/calculate")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<BaseResponse<VDASummary>> calculateVDAGains(
            @RequestBody CalculateRequest request) {

        log.info("Manual VDA calculation for {} transactions", request.getTransactions().size());

        VDASummary summary = cryptoVDAService.calculateVDAGains(
                request.getTransactions(),
                request.getFinancialYear()
        );

        return ResponseEntity.ok(BaseResponse.success(
                summary,
                "VDA gains calculated successfully"
        ));
    }

    /**
     * Calculate request DTO
     */
    @lombok.Data
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class CalculateRequest {
        private List<VDATransaction> transactions;
        private String financialYear;
    }
}

