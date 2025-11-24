package com.tax.rakshak.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;

/**
 * Service for generating and validating signed URLs
 */
@Slf4j
@Service
public class SignedUrlService {

    @Value("${signed.url.secret:ChangeThisToASecureSecretKey123!}")
    private String urlSecret;

    @Value("${signed.url.validity.minutes:5}")
    private int validityMinutes;

    @Value("${server.base.url:http://localhost:8080}")
    private String baseUrl;

    private static final String HMAC_ALGORITHM = "HmacSHA256";

    /**
     * Generate signed URL for document download
     */
    public String generateSignedUrl(Long documentId, String filename) {
        try {
            long expiryTimestamp = Instant.now().plusSeconds(validityMinutes * 60).getEpochSecond();
            
            String dataToSign = documentId + "|" + filename + "|" + expiryTimestamp;
            String signature = generateSignature(dataToSign);

            String signedUrl = String.format(
                    "%s/api/v1/documents/download/%d?expires=%d&signature=%s",
                    baseUrl,
                    documentId,
                    expiryTimestamp,
                    signature
            );

            log.debug("Generated signed URL for document ID: {} (expires in {} minutes)", 
                    documentId, validityMinutes);

            return signedUrl;

        } catch (Exception e) {
            log.error("Failed to generate signed URL: {}", e.getMessage());
            throw new RuntimeException("Failed to generate signed URL", e);
        }
    }

    /**
     * Validate signed URL
     */
    public boolean validateSignedUrl(Long documentId, String filename, long expiryTimestamp, String signature) {
        try {
            // Check if URL has expired
            if (Instant.now().getEpochSecond() > expiryTimestamp) {
                log.warn("Signed URL expired for document ID: {}", documentId);
                return false;
            }

            // Validate signature
            String dataToSign = documentId + "|" + filename + "|" + expiryTimestamp;
            String expectedSignature = generateSignature(dataToSign);

            boolean valid = expectedSignature.equals(signature);
            
            if (!valid) {
                log.warn("Invalid signature for document ID: {}", documentId);
            }

            return valid;

        } catch (Exception e) {
            log.error("Failed to validate signed URL: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Generate HMAC signature
     */
    private String generateSignature(String data) throws Exception {
        Mac mac = Mac.getInstance(HMAC_ALGORITHM);
        SecretKeySpec secretKeySpec = new SecretKeySpec(
                urlSecret.getBytes(StandardCharsets.UTF_8),
                HMAC_ALGORITHM
        );
        mac.init(secretKeySpec);
        byte[] signatureBytes = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
        return Base64.getUrlEncoder().withoutPadding().encodeToString(signatureBytes);
    }

    /**
     * Get URL validity in minutes
     */
    public int getValidityMinutes() {
        return validityMinutes;
    }
}

