package com.tax.rakshak.itportal;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tax.rakshak.itportal.dto.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Service to integrate with Income Tax e-filing portal REST APIs
 * 
 * Official IT Portal: https://eportal.incometax.gov.in
 * API Documentation: https://www.incometax.gov.in/iec/foportal/help/api-documentation
 * 
 * Features:
 * - OAuth2 authentication
 * - Pull pre-fill data (Form 26AS, AIS/TIS)
 * - Upload ITR JSON
 * - E-verify via Aadhaar OTP / Netbanking
 * - Check filing status
 * - Download ITR-V
 * - File revised returns
 */
@Slf4j
@Service
public class IncomeTaxPortalService {

    private final WebClient webClient;
    private final ObjectMapper objectMapper;

    @Value("${app.it-portal.base-url:https://eportal.incometax.gov.in/iec/servicesapi}")
    private String itPortalBaseUrl;

    @Value("${app.it-portal.oauth-url:https://eportal.incometax.gov.in/iec/oauth}")
    private String oauthUrl;

    @Value("${app.it-portal.client-id}")
    private String clientId;

    @Value("${app.it-portal.client-secret}")
    private String clientSecret;

    // Token storage (in production, use Redis or database)
    private final Map<String, ITPortalAuthResponse> tokenCache = new HashMap<>();

    public IncomeTaxPortalService(WebClient.Builder webClientBuilder, ObjectMapper objectMapper) {
        this.webClient = webClientBuilder.build();
        this.objectMapper = objectMapper;
    }

    /**
     * Step 1: Authenticate with IT portal (OAuth2)
     */
    public ITPortalAuthResponse authenticate(String pan, String password) {
        log.info("Authenticating with IT portal for PAN: {}", maskPAN(pan));

        try {
            ITPortalAuthResponse response = webClient.post()
                    .uri(oauthUrl + "/token")
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .bodyValue(buildAuthBody(pan, password))
                    .retrieve()
                    .bodyToMono(ITPortalAuthResponse.class)
                    .block();

            if (response != null) {
                response.setPan(pan);
                response.setIssuedAt(LocalDateTime.now());
                response.setExpiresAt(LocalDateTime.now().plusSeconds(response.getExpiresIn()));
                
                // Cache token
                tokenCache.put(pan, response);
                
                log.info("Successfully authenticated for PAN: {}", maskPAN(pan));
            }

            return response;

        } catch (WebClientResponseException e) {
            log.error("Authentication failed for PAN: {}. Status: {}, Response: {}", 
                    maskPAN(pan), e.getStatusCode(), e.getResponseBodyAsString());
            throw new RuntimeException("IT Portal authentication failed: " + e.getMessage());
        } catch (Exception e) {
            log.error("Error during IT portal authentication", e);
            throw new RuntimeException("IT Portal authentication error: " + e.getMessage());
        }
    }

    /**
     * Step 2: Pull pre-fill data (Form 26AS, AIS/TIS)
     */
    public PreFillDataResponse getPreFillData(String pan, String assessmentYear) {
        log.info("Fetching pre-fill data for PAN: {}, AY: {}", maskPAN(pan), assessmentYear);

        String token = getValidToken(pan);

        try {
            PreFillDataResponse response = webClient.get()
                    .uri(itPortalBaseUrl + "/itr/prefill", uriBuilder -> uriBuilder
                            .queryParam("pan", pan)
                            .queryParam("assessmentYear", assessmentYear)
                            .build())
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                    .retrieve()
                    .bodyToMono(PreFillDataResponse.class)
                    .block();

            log.info("Successfully fetched pre-fill data for PAN: {}", maskPAN(pan));
            return response;

        } catch (WebClientResponseException e) {
            log.error("Failed to fetch pre-fill data. Status: {}, Response: {}", 
                    e.getStatusCode(), e.getResponseBodyAsString());
            throw new RuntimeException("Failed to fetch pre-fill data: " + e.getMessage());
        }
    }

    /**
     * Step 3: Upload ITR JSON
     */
    public ITRUploadResponse uploadITR(ITRUploadRequest request) {
        log.info("Uploading ITR for PAN: {}, AY: {}, Type: {}, Filing: {}", 
                maskPAN(request.getPan()), request.getAssessmentYear(), 
                request.getItrType(), request.getFilingType());

        String token = getValidToken(request.getPan());
        
        // Determine endpoint based on filing type
        String endpoint = determineUploadEndpoint(request.getFilingType());

        try {
            ITRUploadResponse response = webClient.post()
                    .uri(itPortalBaseUrl + endpoint)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(request)
                    .retrieve()
                    .bodyToMono(ITRUploadResponse.class)
                    .block();

            if (response != null && response.getSuccess()) {
                log.info("Successfully uploaded ITR. Acknowledgement: {}", 
                        response.getAcknowledgementNumber());
            } else {
                log.warn("ITR upload failed: {}", response != null ? response.getMessage() : "Unknown error");
            }

            return response;

        } catch (WebClientResponseException e) {
            log.error("ITR upload failed. Status: {}, Response: {}", 
                    e.getStatusCode(), e.getResponseBodyAsString());
            
            // Extract error code from response
            String errorCode = extractErrorCode(e.getResponseBodyAsString());
            ITRPortalErrorMapper.ErrorDetail errorDetail = ITRPortalErrorMapper.getErrorDetail(errorCode);
            
            // Parse error response with user-friendly message
            ITRUploadResponse errorResponse = ITRUploadResponse.builder()
                    .success(false)
                    .message(errorDetail.getMessageEnglish())
                    .errorCode(errorCode != null ? errorCode : String.valueOf(e.getStatusCode().value()))
                    .errorMessage(errorDetail.getFormattedMessage())
                    .build();
            
            log.info("Mapped error code {} to user message: {}", errorCode, errorDetail.getMessageEnglish());
            return errorResponse;
        }
    }

    /**
     * Step 4A: Request Aadhaar OTP for e-verification
     */
    public String requestAadhaarOTP(String acknowledgementNumber, String aadhaarLast4) {
        log.info("Requesting Aadhaar OTP for acknowledgement: {}", acknowledgementNumber);

        String pan = extractPANFromAckNumber(acknowledgementNumber);
        String token = getValidToken(pan);

        try {
            Map<String, String> response = webClient.post()
                    .uri(itPortalBaseUrl + "/itr/everify/aadhaar/request-otp")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(Map.of(
                            "acknowledgementNumber", acknowledgementNumber,
                            "aadhaarLast4", aadhaarLast4
                    ))
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();

            String transactionId = response != null ? response.get("transactionId") : null;
            log.info("Aadhaar OTP requested. Transaction ID: {}", transactionId);
            return transactionId;

        } catch (WebClientResponseException e) {
            log.error("Failed to request Aadhaar OTP. Status: {}, Response: {}", 
                    e.getStatusCode(), e.getResponseBodyAsString());
            throw new RuntimeException("Failed to request Aadhaar OTP: " + e.getMessage());
        }
    }

    /**
     * Step 4B: E-verify using Aadhaar OTP
     */
    public EVerifyResponse eVerify(EVerifyRequest request) {
        log.info("E-verifying ITR. Acknowledgement: {}, Mode: {}", 
                request.getAcknowledgementNumber(), request.getVerifyMode());

        String pan = extractPANFromAckNumber(request.getAcknowledgementNumber());
        String token = getValidToken(pan);

        try {
            EVerifyResponse response = webClient.post()
                    .uri(itPortalBaseUrl + "/itr/everify")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(request)
                    .retrieve()
                    .bodyToMono(EVerifyResponse.class)
                    .block();

            if (response != null && response.getSuccess()) {
                log.info("Successfully e-verified ITR. Acknowledgement: {}", 
                        request.getAcknowledgementNumber());
            } else {
                log.warn("E-verification failed: {}", response != null ? response.getMessage() : "Unknown error");
            }

            return response;

        } catch (WebClientResponseException e) {
            log.error("E-verification failed. Status: {}, Response: {}", 
                    e.getStatusCode(), e.getResponseBodyAsString());
            
            EVerifyResponse errorResponse = EVerifyResponse.builder()
                    .success(false)
                    .message("E-verification failed: " + e.getMessage())
                    .status("FAILED")
                    .build();
            
            return errorResponse;
        }
    }

    /**
     * Step 5: Check ITR filing status
     */
    public ITRStatusResponse checkStatus(String acknowledgementNumber) {
        log.info("Checking ITR status for acknowledgement: {}", acknowledgementNumber);

        String pan = extractPANFromAckNumber(acknowledgementNumber);
        String token = getValidToken(pan);

        try {
            ITRStatusResponse response = webClient.get()
                    .uri(itPortalBaseUrl + "/itr/status", uriBuilder -> uriBuilder
                            .queryParam("acknowledgementNumber", acknowledgementNumber)
                            .build())
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                    .retrieve()
                    .bodyToMono(ITRStatusResponse.class)
                    .block();

            log.info("ITR status: {}", response != null ? response.getStatus() : "Unknown");
            return response;

        } catch (WebClientResponseException e) {
            log.error("Failed to fetch ITR status. Status: {}, Response: {}", 
                    e.getStatusCode(), e.getResponseBodyAsString());
            throw new RuntimeException("Failed to fetch ITR status: " + e.getMessage());
        }
    }

    /**
     * Step 6: Download ITR-V PDF
     */
    public byte[] downloadITRV(String acknowledgementNumber) {
        log.info("Downloading ITR-V for acknowledgement: {}", acknowledgementNumber);

        String pan = extractPANFromAckNumber(acknowledgementNumber);
        String token = getValidToken(pan);

        try {
            byte[] pdfBytes = webClient.get()
                    .uri(itPortalBaseUrl + "/itr/itr-v/download", uriBuilder -> uriBuilder
                            .queryParam("acknowledgementNumber", acknowledgementNumber)
                            .build())
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                    .retrieve()
                    .bodyToMono(byte[].class)
                    .block();

            log.info("Successfully downloaded ITR-V. Size: {} bytes", 
                    pdfBytes != null ? pdfBytes.length : 0);
            return pdfBytes;

        } catch (WebClientResponseException e) {
            log.error("Failed to download ITR-V. Status: {}, Response: {}", 
                    e.getStatusCode(), e.getResponseBodyAsString());
            throw new RuntimeException("Failed to download ITR-V: " + e.getMessage());
        }
    }

    /**
     * Step 7: File revised ITR (Section 139(5))
     * Note: This is now handled by uploadITR with filingType=REVISED
     * Keeping for backward compatibility
     */
    @Deprecated
    public ITRUploadResponse fileRevisedITR(RevisedITRRequest request) {
        log.warn("Using deprecated fileRevisedITR method. Use uploadITR with filingType=REVISED instead");
        log.info("Filing revised ITR for PAN: {}, Original Ack: {}", 
                maskPAN(request.getPan()), request.getOriginalAcknowledgementNumber());

        String token = getValidToken(request.getPan());

        try {
            ITRUploadResponse response = webClient.post()
                    .uri(itPortalBaseUrl + "/itr/revised")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(request)
                    .retrieve()
                    .bodyToMono(ITRUploadResponse.class)
                    .block();

            if (response != null && response.getSuccess()) {
                log.info("Successfully filed revised ITR. New Acknowledgement: {}", 
                        response.getAcknowledgementNumber());
            } else {
                log.warn("Revised ITR upload failed: {}", response != null ? response.getMessage() : "Unknown error");
            }

            return response;

        } catch (WebClientResponseException e) {
            log.error("Revised ITR upload failed. Status: {}, Response: {}", 
                    e.getStatusCode(), e.getResponseBodyAsString());
            
            ITRUploadResponse errorResponse = ITRUploadResponse.builder()
                    .success(false)
                    .message("Revised ITR upload failed: " + e.getMessage())
                    .errorCode(String.valueOf(e.getStatusCode().value()))
                    .errorMessage(e.getResponseBodyAsString())
                    .build();
            
            return errorResponse;
        }
    }

    /**
     * Refresh OAuth token
     */
    public ITPortalAuthResponse refreshToken(String pan) {
        log.info("Refreshing IT portal token for PAN: {}", maskPAN(pan));

        ITPortalAuthResponse cachedToken = tokenCache.get(pan);
        if (cachedToken == null || cachedToken.getRefreshToken() == null) {
            throw new RuntimeException("No refresh token available. Please re-authenticate.");
        }

        try {
            Map<String, String> body = new HashMap<>();
            body.put("grant_type", "refresh_token");
            body.put("refresh_token", cachedToken.getRefreshToken());
            body.put("client_id", clientId);
            body.put("client_secret", clientSecret);

            ITPortalAuthResponse response = webClient.post()
                    .uri(oauthUrl + "/token")
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .bodyValue(body)
                    .retrieve()
                    .bodyToMono(ITPortalAuthResponse.class)
                    .block();

            if (response != null) {
                response.setPan(pan);
                response.setIssuedAt(LocalDateTime.now());
                response.setExpiresAt(LocalDateTime.now().plusSeconds(response.getExpiresIn()));
                
                // Update cache
                tokenCache.put(pan, response);
                
                log.info("Successfully refreshed token for PAN: {}", maskPAN(pan));
            }

            return response;

        } catch (WebClientResponseException e) {
            log.error("Token refresh failed for PAN: {}. Status: {}, Response: {}", 
                    maskPAN(pan), e.getStatusCode(), e.getResponseBodyAsString());
            throw new RuntimeException("Token refresh failed: " + e.getMessage());
        }
    }

    // Helper methods

    private String buildAuthBody(String pan, String password) {
        return String.format("grant_type=password&username=%s&password=%s&client_id=%s&client_secret=%s",
                pan, password, clientId, clientSecret);
    }

    private String getValidToken(String pan) {
        ITPortalAuthResponse token = tokenCache.get(pan);
        
        if (token == null) {
            throw new RuntimeException("No authentication token found. Please authenticate first.");
        }

        // Check if token expired
        if (LocalDateTime.now().isAfter(token.getExpiresAt().minusMinutes(5))) {
            log.info("Token expired or expiring soon. Refreshing...");
            token = refreshToken(pan);
        }

        return token.getAccessToken();
    }

    private String extractPANFromAckNumber(String acknowledgementNumber) {
        // Acknowledgement number format: PANNNNNNNNNNNNN (PAN + 9 digits)
        // Extract first 10 characters as PAN
        if (acknowledgementNumber != null && acknowledgementNumber.length() >= 10) {
            return acknowledgementNumber.substring(0, 10);
        }
        throw new RuntimeException("Invalid acknowledgement number format");
    }

    /**
     * Determine upload endpoint based on filing type
     */
    private String determineUploadEndpoint(String filingType) {
        if (filingType == null) {
            return "/itr/upload";  // Default: original return
        }
        
        return switch (filingType.toUpperCase()) {
            case "ORIGINAL" -> "/itr/upload";
            case "REVISED" -> "/itr/revised";
            case "BELATED" -> "/itr/belated";
            case "UPDATED" -> "/itr/updated";
            default -> {
                log.warn("Unknown filing type: {}. Using default /itr/upload", filingType);
                yield "/itr/upload";
            }
        };
    }

    /**
     * Extract error code from portal response
     */
    private String extractErrorCode(String responseBody) {
        if (responseBody == null || responseBody.isEmpty()) {
            return null;
        }

        try {
            // Try to extract error code from JSON response
            // Common patterns: {"errorCode": "ITR-VAL-001"} or {"error": "ITR-VAL-001"}
            if (responseBody.contains("errorCode")) {
                int start = responseBody.indexOf("errorCode") + 12;
                int end = responseBody.indexOf("\"", start);
                if (end > start) {
                    return responseBody.substring(start, end);
                }
            }

            if (responseBody.contains("error")) {
                int start = responseBody.indexOf("error") + 8;
                int end = responseBody.indexOf("\"", start);
                if (end > start) {
                    String code = responseBody.substring(start, end);
                    if (code.startsWith("ITR-") || ITRPortalErrorMapper.hasErrorCode(code)) {
                        return code;
                    }
                }
            }

            // Look for pattern ITR-XXX-NNN anywhere in response
            java.util.regex.Pattern pattern = java.util.regex.Pattern.compile("ITR-[A-Z]+-\\d+");
            java.util.regex.Matcher matcher = pattern.matcher(responseBody);
            if (matcher.find()) {
                return matcher.group();
            }

        } catch (Exception ex) {
            log.warn("Failed to extract error code from response", ex);
        }

        return null;
    }

    private String maskPAN(String pan) {
        if (pan == null || pan.length() < 10) return "INVALID";
        return pan.substring(0, 3) + "XXX" + pan.substring(6, 10);
    }
}

