package com.tax.rakshak.capitalgains;

import com.tax.rakshak.capitalgains.dto.*;
import com.tax.rakshak.common.response.BaseResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * Controller for capital gains calculations
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/capital-gains")
@RequiredArgsConstructor
public class CapitalGainsController {

    private final BrokerStatementParser brokerStatementParser;
    private final CapitalGainsService capitalGainsService;

    /**
     * Upload broker statement and calculate capital gains
     * POST /api/v1/capital-gains/upload
     */
    @PostMapping("/upload")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<BaseResponse<CapitalGainsSummary>> uploadBrokerStatement(
            @RequestParam("file") MultipartFile file,
            @RequestParam("broker") String broker,
            @RequestParam("financialYear") String financialYear) {

        log.info("Capital gains calculation request: broker={}, FY={}", broker, financialYear);

        try {
            // Parse broker statement
            List<TradeTransaction> transactions = brokerStatementParser.parseStatement(file, broker);

            // Calculate capital gains
            CapitalGainsSummary summary = capitalGainsService.calculateCapitalGains(
                    transactions, financialYear);

            String message = String.format(
                    "Capital gains calculated. Total tax: ₹%,d (STCG: ₹%,d, LTCG: ₹%,d)",
                    summary.getTotalTax().longValue(),
                    summary.getStcgTax().longValue(),
                    summary.getLtcgTax().longValue()
            );

            return ResponseEntity.ok(BaseResponse.success(summary, message));

        } catch (Exception e) {
            log.error("Error processing broker statement", e);
            return ResponseEntity.badRequest()
                    .body(BaseResponse.error("Failed to process broker statement: " + e.getMessage()));
        }
    }

    /**
     * Generate Schedule 112A
     * POST /api/v1/capital-gains/schedule-112a
     */
    @PostMapping("/schedule-112a")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<BaseResponse<Schedule112A>> generateSchedule112A(
            @RequestBody CapitalGainsSummary summary) {

        log.info("Generating Schedule 112A for AY: {}", summary.getAssessmentYear());

        Schedule112A schedule = capitalGainsService.generateSchedule112A(summary);

        return ResponseEntity.ok(BaseResponse.success(
                schedule,
                "Schedule 112A generated successfully"
        ));
    }

    /**
     * Generate Schedule CG
     * POST /api/v1/capital-gains/schedule-cg
     */
    @PostMapping("/schedule-cg")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<BaseResponse<ScheduleCG>> generateScheduleCG(
            @RequestBody CapitalGainsSummary summary) {

        log.info("Generating Schedule CG for AY: {}", summary.getAssessmentYear());

        ScheduleCG schedule = capitalGainsService.generateScheduleCG(summary);

        return ResponseEntity.ok(BaseResponse.success(
                schedule,
                "Schedule CG generated successfully"
        ));
    }

    /**
     * Calculate capital gains from transactions
     * POST /api/v1/capital-gains/calculate
     */
    @PostMapping("/calculate")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<BaseResponse<CapitalGainsSummary>> calculateCapitalGains(
            @RequestBody CalculateRequest request) {

        log.info("Manual capital gains calculation for {} transactions", 
                request.getTransactions().size());

        CapitalGainsSummary summary = capitalGainsService.calculateCapitalGains(
                request.getTransactions(),
                request.getFinancialYear()
        );

        return ResponseEntity.ok(BaseResponse.success(
                summary,
                "Capital gains calculated successfully"
        ));
    }

    /**
     * Calculate request DTO
     */
    @lombok.Data
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class CalculateRequest {
        private List<TradeTransaction> transactions;
        private String financialYear;
    }
}

