package com.tax.rakshak.itrgen;

import com.tax.rakshak.common.response.BaseResponse;
import com.tax.rakshak.itrgen.dto.ITRGenerationInput;
import com.tax.rakshak.itrgen.dto.ITRJsonResponse;
import com.tax.rakshak.ratelimit.RateLimited;
import com.tax.rakshak.ratelimit.RateLimitType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * Controller for ITR JSON generation
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/itr")
@RequiredArgsConstructor
public class ITRJsonGeneratorController {

    private final ITRJsonGeneratorService itrJsonGeneratorService;

    /**
     * Generate ITR JSON
     * POST /api/v1/itr/generate
     */
    @PostMapping("/generate")
    @PreAuthorize("hasRole('USER')")
    @RateLimited(type = RateLimitType.ITR_FILING, checkSubscription = true)
    public ResponseEntity<BaseResponse<ITRJsonResponse>> generateITR(
            @RequestBody ITRGenerationInput input) {

        log.info("ITR generation request for AY: {}, Type: {}", 
                input.getAssessmentYear(), input.getItrType());

        ITRJsonResponse response = itrJsonGeneratorService.generateITRJson(input);

        String message = String.format(
                "%s generated successfully for AY %s. Total Income: %s, Tax: %s, %s: %s",
                response.getItrType(),
                response.getAssessmentYear(),
                response.getSummary().getTotalIncome(),
                response.getSummary().getTaxPayable(),
                response.getSummary().getRefundOrDemand(),
                response.getSummary().getRefundOrDemandAmount()
        );

        return ResponseEntity.ok(BaseResponse.success(response, message));
    }

    /**
     * Download ITR JSON as file
     * POST /api/v1/itr/download
     */
    @PostMapping("/download")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<byte[]> downloadITRJson(
            @RequestBody ITRGenerationInput input) {

        log.info("ITR JSON download request for AY: {}", input.getAssessmentYear());

        ITRJsonResponse response = itrJsonGeneratorService.generateITRJson(input);

        String filename = String.format("%s_%s_%s.json",
                response.getItrType(),
                input.getPersonalInfo().getPan(),
                input.getAssessmentYear().replace("-", ""));

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, 
                        "attachment; filename=" + filename)
                .contentType(MediaType.APPLICATION_JSON)
                .body(response.getItrJson().getBytes());
    }

    /**
     * Validate ITR data before generation
     * POST /api/v1/itr/validate
     */
    @PostMapping("/validate")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<BaseResponse<ValidationResult>> validateITRData(
            @RequestBody ITRGenerationInput input) {

        log.info("ITR data validation request");

        // Perform validations
        ValidationResult result = performValidation(input);

        return ResponseEntity.ok(BaseResponse.success(
                result,
                result.isValid() ? "Validation successful" : "Validation failed"
        ));
    }

    private ValidationResult performValidation(ITRGenerationInput input) {
        java.util.List<String> errors = new java.util.ArrayList<>();
        java.util.List<String> warnings = new java.util.ArrayList<>();

        // PAN validation
        if (input.getPersonalInfo() == null || input.getPersonalInfo().getPan() == null) {
            errors.add("PAN is required");
        } else if (!input.getPersonalInfo().getPan().matches("[A-Z]{5}[0-9]{4}[A-Z]")) {
            errors.add("Invalid PAN format");
        }

        // Aadhaar validation
        if (input.getPersonalInfo() != null && input.getPersonalInfo().getAadhaar() != null) {
            if (!input.getPersonalInfo().getAadhaar().matches("\\d{12}")) {
                errors.add("Invalid Aadhaar format");
            }
        }

        // Bank account validation
        if (input.getBankAccounts() == null || input.getBankAccounts().isEmpty()) {
            warnings.add("No bank account provided. Refund cannot be processed without bank details.");
        }

        // Income validation
        if (input.getSalaryIncome() == null && 
            input.getBusinessIncome() == null &&
            (input.getHousePropertyIncome() == null || input.getHousePropertyIncome().isEmpty())) {
            warnings.add("No major income source specified");
        }

        boolean isValid = errors.isEmpty();

        return new ValidationResult(isValid, errors, warnings);
    }

    @lombok.Data
    @lombok.AllArgsConstructor
    public static class ValidationResult {
        private boolean valid;
        private java.util.List<String> errors;
        private java.util.List<String> warnings;
    }
}

