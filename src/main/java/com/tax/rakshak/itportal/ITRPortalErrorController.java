package com.tax.rakshak.itportal;

import com.tax.rakshak.common.response.BaseResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Set;

/**
 * Controller for IT Portal error code lookup
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/it-portal/errors")
@RequiredArgsConstructor
public class ITRPortalErrorController {

    /**
     * Get error details for a specific code
     * GET /api/v1/it-portal/errors/{code}
     */
    @GetMapping("/{code}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<BaseResponse<ITRPortalErrorMapper.ErrorDetail>> getErrorDetails(
            @PathVariable String code) {

        log.info("Looking up error code: {}", code);

        ITRPortalErrorMapper.ErrorDetail errorDetail = ITRPortalErrorMapper.getErrorDetail(code);

        String message = ITRPortalErrorMapper.hasErrorCode(code) ?
                "Error code found: " + code :
                "Error code not found, returning default message";

        return ResponseEntity.ok(BaseResponse.success(errorDetail, message));
    }

    /**
     * Get all available error codes
     * GET /api/v1/it-portal/errors
     */
    @GetMapping
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<BaseResponse<ErrorCodesResponse>> getAllErrorCodes() {

        log.info("Fetching all error codes");

        Set<String> errorCodes = ITRPortalErrorMapper.getAllErrorCodes();

        ErrorCodesResponse response = new ErrorCodesResponse(
                errorCodes.size(),
                errorCodes
        );

        return ResponseEntity.ok(BaseResponse.success(
                response,
                String.format("Found %d error codes", errorCodes.size())
        ));
    }

    /**
     * Search error codes by category
     * GET /api/v1/it-portal/errors/search?category=TDS
     */
    @GetMapping("/search")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<BaseResponse<ErrorCodesResponse>> searchErrorCodes(
            @RequestParam String category) {

        log.info("Searching error codes for category: {}", category);

        Set<String> allCodes = ITRPortalErrorMapper.getAllErrorCodes();
        Set<String> filteredCodes = allCodes.stream()
                .filter(code -> code.contains(category.toUpperCase()))
                .collect(java.util.stream.Collectors.toSet());

        ErrorCodesResponse response = new ErrorCodesResponse(
                filteredCodes.size(),
                filteredCodes
        );

        return ResponseEntity.ok(BaseResponse.success(
                response,
                String.format("Found %d error codes for category: %s", filteredCodes.size(), category)
        ));
    }

    /**
     * Response DTO for error codes list
     */
    @lombok.Data
    @lombok.AllArgsConstructor
    public static class ErrorCodesResponse {
        private int totalCount;
        private Set<String> errorCodes;
    }
}

