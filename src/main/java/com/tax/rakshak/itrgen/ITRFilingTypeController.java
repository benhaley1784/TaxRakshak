package com.tax.rakshak.itrgen;

import com.tax.rakshak.common.response.BaseResponse;
import com.tax.rakshak.itrgen.dto.FilingTypeInfo;
import com.tax.rakshak.itrgen.dto.ITRGenerationInput;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Controller for ITR filing type information
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/itr/filing-types")
@RequiredArgsConstructor
public class ITRFilingTypeController {

    /**
     * Get all filing types with info
     * GET /api/v1/itr/filing-types
     */
    @GetMapping
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<BaseResponse<List<FilingTypeInfo>>> getAllFilingTypes() {
        log.info("Getting all filing type information");

        List<FilingTypeInfo> filingTypes = new ArrayList<>();
        for (ITRGenerationInput.FilingType type : ITRGenerationInput.FilingType.values()) {
            filingTypes.add(FilingTypeInfo.getInfo(type));
        }

        return ResponseEntity.ok(BaseResponse.success(
                filingTypes,
                "Retrieved " + filingTypes.size() + " filing types"
        ));
    }

    /**
     * Get specific filing type info
     * GET /api/v1/itr/filing-types/{type}
     */
    @GetMapping("/{type}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<BaseResponse<FilingTypeInfo>> getFilingTypeInfo(
            @PathVariable String type) {

        log.info("Getting filing type info for: {}", type);

        try {
            ITRGenerationInput.FilingType filingType = ITRGenerationInput.FilingType.valueOf(type.toUpperCase());
            FilingTypeInfo info = FilingTypeInfo.getInfo(filingType);

            return ResponseEntity.ok(BaseResponse.success(
                    info,
                    "Filing type information retrieved"
            ));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(BaseResponse.error(
                    "Invalid filing type: " + type,
                    null
            ));
        }
    }

    /**
     * Check if filing is still possible
     * GET /api/v1/itr/filing-types/can-file
     */
    @GetMapping("/can-file")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<BaseResponse<FilingEligibility>> checkFilingEligibility(
            @RequestParam String filingType,
            @RequestParam String assessmentYear) {

        log.info("Checking filing eligibility: type={}, AY={}", filingType, assessmentYear);

        try {
            ITRGenerationInput.FilingType type = ITRGenerationInput.FilingType.valueOf(filingType.toUpperCase());
            LocalDate currentDate = LocalDate.now();
            
            boolean canFile = FilingTypeInfo.canFile(type, assessmentYear, currentDate);
            FilingTypeInfo info = FilingTypeInfo.getInfo(type);
            
            String message = canFile ? 
                    String.format("✅ You can file %s for AY %s", type.getDescription(), assessmentYear) :
                    String.format("❌ Time limit expired for %s for AY %s", type.getDescription(), assessmentYear);

            FilingEligibility eligibility = new FilingEligibility(
                    canFile,
                    message,
                    info.getTimeLimitInfo(),
                    info.getPenaltyInfo()
            );

            return ResponseEntity.ok(BaseResponse.success(eligibility, message));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(BaseResponse.error(
                    "Invalid filing type: " + filingType,
                    null
            ));
        }
    }

    /**
     * Filing eligibility DTO
     */
    @lombok.Data
    @lombok.AllArgsConstructor
    public static class FilingEligibility {
        private Boolean canFile;
        private String message;
        private String timeLimitInfo;
        private String penaltyInfo;
    }
}

