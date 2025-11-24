package com.tax.rakshak.deductions;

import com.tax.rakshak.common.response.BaseResponse;
import com.tax.rakshak.deductions.dto.ChapterVIAInput;
import com.tax.rakshak.deductions.dto.ChapterVIAResult;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * Controller for Chapter VI-A deductions
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/deductions/chapter-vi-a")
@RequiredArgsConstructor
public class DeductionsChapterVIAController {

    private final DeductionsChapterVIAService deductionsService;

    /**
     * Calculate all Chapter VI-A deductions
     * POST /api/v1/deductions/chapter-vi-a/calculate
     */
    @PostMapping("/calculate")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<BaseResponse<ChapterVIAResult>> calculateDeductions(
            @Valid @RequestBody ChapterVIAInput input) {

        log.info("Chapter VI-A deductions calculation request for AY: {}", input.getAssessmentYear());

        ChapterVIAResult result = deductionsService.calculateDeductions(input);

        String message = String.format(
                "Deductions calculated. Total allowed: ₹%,d (saves ₹%,d in taxes)",
                result.getTotalDeductionsAllowed().longValue(),
                result.getEstimatedTaxSavings().longValue()
        );

        return ResponseEntity.ok(BaseResponse.success(result, message));
    }

    /**
     * Get deduction limits for an assessment year
     * GET /api/v1/deductions/chapter-vi-a/limits/{assessmentYear}
     */
    @GetMapping("/limits/{assessmentYear}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<BaseResponse<DeductionLimits>> getDeductionLimits(
            @PathVariable String assessmentYear) {

        log.info("Fetching deduction limits for AY: {}", assessmentYear);

        DeductionLimits limits = DeductionLimits.builder()
                .assessmentYear(assessmentYear)
                .section80C(150000)
                .section80CCD1B(50000)
                .section80D_Self_Below60(25000)
                .section80D_Self_Senior(50000)
                .section80D_Parents_Below60(25000)
                .section80D_Parents_Senior(50000)
                .section80DD_Normal(75000)
                .section80DD_Severe(125000)
                .section80DDB_Below60(40000)
                .section80DDB_Senior(100000)
                .section80E("No limit")
                .section80EEA(150000)
                .section80EEB(150000)
                .section80TTA(10000)
                .section80TTB(50000)
                .section80U_Normal(75000)
                .section80U_Severe(125000)
                .build();

        return ResponseEntity.ok(BaseResponse.success(limits, "Deduction limits retrieved"));
    }

    /**
     * Deduction limits DTO
     */
    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class DeductionLimits {
        private String assessmentYear;
        private Integer section80C;
        private Integer section80CCD1B;
        private Integer section80D_Self_Below60;
        private Integer section80D_Self_Senior;
        private Integer section80D_Parents_Below60;
        private Integer section80D_Parents_Senior;
        private Integer section80DD_Normal;
        private Integer section80DD_Severe;
        private Integer section80DDB_Below60;
        private Integer section80DDB_Senior;
        private String section80E;
        private Integer section80EEA;
        private Integer section80EEB;
        private Integer section80TTA;
        private Integer section80TTB;
        private Integer section80U_Normal;
        private Integer section80U_Severe;
    }
}

