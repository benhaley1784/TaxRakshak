package com.tax.rakshak.othersources;

import com.tax.rakshak.common.response.BaseResponse;
import com.tax.rakshak.othersources.dto.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * Controller for Other Sources income calculation
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/other-sources")
@RequiredArgsConstructor
public class OtherSourcesController {

    private final OtherSourcesService otherSourcesService;

    /**
     * Calculate income from other sources
     * POST /api/v1/other-sources/calculate
     */
    @PostMapping("/calculate")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<BaseResponse<OtherSourcesResult>> calculateOtherSources(
            @RequestBody CalculateRequest request) {

        log.info("Calculating other sources income");

        OtherSourcesResult result = otherSourcesService.calculateOtherSourcesIncome(
                request.getInterestIncome(),
                request.getRentalIncome(),
                request.getFreelanceIncome(),
                request.getLotteryWinnings(),
                request.getOtherIncome()
        );

        String message = String.format(
                "Other sources income calculated. Total: ₹%,d (Interest: ₹%,d, Rental: ₹%,d, Freelance: ₹%,d, Lottery: ₹%,d, Other: ₹%,d)",
                result.getTotalTaxableIncome().longValue(),
                result.getNetInterestIncome().longValue(),
                result.getNetRentalIncome().longValue(),
                result.getNetFreelanceIncome().longValue(),
                result.getNetWinnings().longValue(),
                result.getTotalDividends().add(result.getNetFamilyPension())
                        .add(result.getDirectorFees()).add(result.getMiscellaneousIncome()).longValue()
        );

        return ResponseEntity.ok(BaseResponse.success(result, message));
    }

    /**
     * Calculate request DTO
     */
    @lombok.Data
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class CalculateRequest {
        private InterestIncomeInput interestIncome;
        private RentalIncomeInput rentalIncome;
        private FreelanceIncomeInput freelanceIncome;
        private LotteryWinningsInput lotteryWinnings;
        private OtherIncomeInput otherIncome;
    }
}

