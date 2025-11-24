package com.tax.rakshak.itportal;

import com.tax.rakshak.common.response.BaseResponse;
import com.tax.rakshak.itportal.dto.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * Controller for IT portal integration
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/it-portal")
@RequiredArgsConstructor
public class IncomeTaxPortalController {

    private final IncomeTaxPortalService itPortalService;

    /**
     * Step 1: Authenticate with IT portal
     * POST /api/v1/it-portal/authenticate
     */
    @PostMapping("/authenticate")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<BaseResponse<ITPortalAuthResponse>> authenticate(
            @RequestBody AuthenticateRequest request) {

        log.info("IT portal authentication request");

        ITPortalAuthResponse response = itPortalService.authenticate(
                request.getPan(),
                request.getPassword()
        );

        return ResponseEntity.ok(BaseResponse.success(
                response,
                "Successfully authenticated with IT portal"
        ));
    }

    /**
     * Step 2: Get pre-fill data
     * GET /api/v1/it-portal/prefill
     */
    @GetMapping("/prefill")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<BaseResponse<PreFillDataResponse>> getPreFillData(
            @RequestParam String pan,
            @RequestParam String assessmentYear) {

        log.info("Fetching pre-fill data for AY: {}", assessmentYear);

        PreFillDataResponse response = itPortalService.getPreFillData(pan, assessmentYear);

        return ResponseEntity.ok(BaseResponse.success(
                response,
                "Pre-fill data fetched successfully"
        ));
    }

    /**
     * Step 3: Upload ITR
     * POST /api/v1/it-portal/upload
     */
    @PostMapping("/upload")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<BaseResponse<ITRUploadResponse>> uploadITR(
            @RequestBody ITRUploadRequest request) {

        log.info("ITR upload request for AY: {}, Type: {}", 
                request.getAssessmentYear(), request.getItrType());

        ITRUploadResponse response = itPortalService.uploadITR(request);

        if (response.getSuccess()) {
            return ResponseEntity.ok(BaseResponse.success(
                    response,
                    String.format("ITR uploaded successfully. Acknowledgement: %s", 
                            response.getAcknowledgementNumber())
            ));
        } else {
            return ResponseEntity.ok(BaseResponse.error(
                    response.getMessage(),
                    new BaseResponse.ErrorDetails(
                            response.getErrorCode(),
                            response.getErrorMessage(),
                            null
                    )
            ));
        }
    }

    /**
     * Step 4A: Request Aadhaar OTP
     * POST /api/v1/it-portal/everify/request-otp
     */
    @PostMapping("/everify/request-otp")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<BaseResponse<String>> requestAadhaarOTP(
            @RequestBody RequestOTPRequest request) {

        log.info("Requesting Aadhaar OTP for acknowledgement: {}", 
                request.getAcknowledgementNumber());

        String transactionId = itPortalService.requestAadhaarOTP(
                request.getAcknowledgementNumber(),
                request.getAadhaarLast4()
        );

        return ResponseEntity.ok(BaseResponse.success(
                transactionId,
                "OTP sent successfully to registered mobile"
        ));
    }

    /**
     * Step 4B: E-verify ITR
     * POST /api/v1/it-portal/everify
     */
    @PostMapping("/everify")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<BaseResponse<EVerifyResponse>> eVerify(
            @RequestBody EVerifyRequest request) {

        log.info("E-verify request for acknowledgement: {}, Mode: {}", 
                request.getAcknowledgementNumber(), request.getVerifyMode());

        EVerifyResponse response = itPortalService.eVerify(request);

        if (response.getSuccess()) {
            return ResponseEntity.ok(BaseResponse.success(
                    response,
                    "ITR e-verified successfully"
            ));
        } else {
            return ResponseEntity.ok(BaseResponse.error(
                    response.getMessage(),
                    null
            ));
        }
    }

    /**
     * Step 5: Check ITR status
     * GET /api/v1/it-portal/status/{acknowledgementNumber}
     */
    @GetMapping("/status/{acknowledgementNumber}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<BaseResponse<ITRStatusResponse>> checkStatus(
            @PathVariable String acknowledgementNumber) {

        log.info("Checking ITR status for: {}", acknowledgementNumber);

        ITRStatusResponse response = itPortalService.checkStatus(acknowledgementNumber);

        return ResponseEntity.ok(BaseResponse.success(
                response,
                String.format("ITR status: %s", response.getStatus())
        ));
    }

    /**
     * Step 6: Download ITR-V
     * GET /api/v1/it-portal/download-itrv/{acknowledgementNumber}
     */
    @GetMapping("/download-itrv/{acknowledgementNumber}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<byte[]> downloadITRV(
            @PathVariable String acknowledgementNumber) {

        log.info("Downloading ITR-V for: {}", acknowledgementNumber);

        byte[] pdfBytes = itPortalService.downloadITRV(acknowledgementNumber);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, 
                        "attachment; filename=ITRV_" + acknowledgementNumber + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdfBytes);
    }

    /**
     * Step 7: File revised ITR
     * POST /api/v1/it-portal/revised
     */
    @PostMapping("/revised")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<BaseResponse<ITRUploadResponse>> fileRevisedITR(
            @RequestBody RevisedITRRequest request) {

        log.info("Filing revised ITR for original acknowledgement: {}", 
                request.getOriginalAcknowledgementNumber());

        ITRUploadResponse response = itPortalService.fileRevisedITR(request);

        if (response.getSuccess()) {
            return ResponseEntity.ok(BaseResponse.success(
                    response,
                    String.format("Revised ITR filed successfully. New Acknowledgement: %s", 
                            response.getAcknowledgementNumber())
            ));
        } else {
            return ResponseEntity.ok(BaseResponse.error(
                    response.getMessage(),
                    new BaseResponse.ErrorDetails(
                            response.getErrorCode(),
                            response.getErrorMessage(),
                            null
                    )
            ));
        }
    }

    /**
     * Refresh OAuth token
     * POST /api/v1/it-portal/refresh-token
     */
    @PostMapping("/refresh-token")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<BaseResponse<ITPortalAuthResponse>> refreshToken(
            @RequestParam String pan) {

        log.info("Refreshing IT portal token");

        ITPortalAuthResponse response = itPortalService.refreshToken(pan);

        return ResponseEntity.ok(BaseResponse.success(
                response,
                "Token refreshed successfully"
        ));
    }

    // Request DTOs

    @lombok.Data
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class AuthenticateRequest {
        private String pan;
        private String password;
    }

    @lombok.Data
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class RequestOTPRequest {
        private String acknowledgementNumber;
        private String aadhaarLast4;
    }
}

