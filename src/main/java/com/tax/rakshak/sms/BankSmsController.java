package com.tax.rakshak.sms;

import com.tax.rakshak.aspect.RateLimited;
import com.tax.rakshak.common.response.BaseResponse;
import com.tax.rakshak.sms.dto.BankTransaction;
import com.tax.rakshak.sms.dto.BatchParseRequest;
import com.tax.rakshak.sms.dto.BatchParseResponse;
import com.tax.rakshak.sms.dto.InvestmentTracker;
import com.tax.rakshak.sms.dto.ParseRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST API for Bank SMS Parser and Investment Tracker
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/bank-sms")
@RequiredArgsConstructor
public class BankSmsController {

    private final BankSmsParserService parserService;
    private final InvestmentTrackerService trackerService;

    /**
     * Parse single SMS or email content
     */
    @PostMapping("/parse")
    @PreAuthorize("hasRole('USER')")
    @RateLimited(name = "basic")
    public BaseResponse<BankTransaction> parseSms(
            @RequestBody ParseRequest request,
            Authentication authentication) {

        log.info("Parsing {} content for user: {}", request.getSource(), authentication.getName());

        BankTransaction transaction = parserService.parseSms(request.getContent(), request.getSource());

        if (transaction == null) {
            return BaseResponse.error("Failed to parse transaction", 
                    new BaseResponse.ErrorDetails("PARSE_FAILED", "Could not extract transaction from content", null));
        }

        // Automatically add to tracker if it's a tax-saving investment
        if (Boolean.TRUE.equals(transaction.getTaxSaving())) {
            String userId = authentication.getName();
            trackerService.addTransaction(userId, transaction);
            log.info("Added tax-saving transaction to tracker: {}", transaction.getCategory());
        }

        return BaseResponse.success(transaction, "Transaction parsed successfully");
    }

    /**
     * Parse multiple SMS/emails in batch
     */
    @PostMapping("/parse-batch")
    @PreAuthorize("hasRole('USER')")
    @RateLimited(name = "heavy")
    public BaseResponse<BatchParseResponse> parseBatch(
            @RequestBody BatchParseRequest request,
            Authentication authentication) {

        log.info("Parsing {} messages for user: {}", request.getMessages().size(), authentication.getName());

        List<BankTransaction> transactions = parserService.parseMultiple(
                request.getMessages(), 
                request.getSource()
        );

        // Add tax-saving transactions to tracker
        String userId = authentication.getName();
        int taxSavingCount = 0;

        for (BankTransaction transaction : transactions) {
            if (Boolean.TRUE.equals(transaction.getTaxSaving())) {
                trackerService.addTransaction(userId, transaction);
                taxSavingCount++;
            }
        }

        BatchParseResponse response = new BatchParseResponse(
                transactions,
                transactions.size(),
                taxSavingCount
        );

        return BaseResponse.success(response, 
                String.format("Parsed %d transactions (%d tax-saving)", 
                        transactions.size(), taxSavingCount));
    }

    /**
     * Get investment tracker for current FY
     */
    @GetMapping("/tracker")
    @PreAuthorize("hasRole('USER')")
    @RateLimited(name = "basic")
    public BaseResponse<InvestmentTracker> getTracker(Authentication authentication) {
        String userId = authentication.getName();
        InvestmentTracker tracker = trackerService.getOrCreateTracker(userId);

        return BaseResponse.success(tracker, "Investment tracker retrieved");
    }

    /**
     * Get monthly breakdown
     */
    @GetMapping("/tracker/monthly")
    @PreAuthorize("hasRole('USER')")
    @RateLimited(name = "basic")
    public BaseResponse<List<InvestmentTrackerService.MonthlyInvestmentSummary>> getMonthlyBreakdown(
            Authentication authentication) {
        
        String userId = authentication.getName();
        List<InvestmentTrackerService.MonthlyInvestmentSummary> breakdown = 
                trackerService.getMonthlyBreakdown(userId);

        return BaseResponse.success(breakdown, "Monthly breakdown retrieved");
    }

    /**
     * Manually add transaction to tracker
     */
    @PostMapping("/tracker/add")
    @PreAuthorize("hasRole('USER')")
    @RateLimited(name = "basic")
    public BaseResponse<InvestmentTracker> addTransaction(
            @RequestBody BankTransaction transaction,
            Authentication authentication) {

        String userId = authentication.getName();
        InvestmentTracker tracker = trackerService.addTransaction(userId, transaction);

        return BaseResponse.success(tracker, "Transaction added to tracker");
    }
}

