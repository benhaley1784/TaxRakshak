package com.tax.rakshak.email;

import com.tax.rakshak.user.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;

/**
 * Service for generating unique email addresses for users
 * Format: {userId}@taxrakshak.in or {hash}@taxrakshak.in
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserEmailService {

    @Value("${app.email.domain:taxrakshak.in}")
    private String emailDomain;

    @Value("${app.email.use-hash:true}")
    private boolean useHash;

    /**
     * Generate unique email address for user
     * 
     * @param user User entity
     * @return Unique email address (e.g., user123@taxrakshak.in or abc123@taxrakshak.in)
     */
    public String generateUserEmail(User user) {
        String localPart;
        
        if (useHash) {
            // Generate hash-based email for privacy
            localPart = generateHash(user.getId().toString());
        } else {
            // Simple user ID based email
            localPart = "user" + user.getId();
        }
        
        String email = localPart + "@" + emailDomain;
        log.info("Generated unique email for user {}: {}", user.getUsername(), email);
        
        return email;
    }

    /**
     * Validate if email belongs to our system
     */
    public boolean isSystemEmail(String email) {
        if (email == null) return false;
        return email.toLowerCase().endsWith("@" + emailDomain);
    }

    /**
     * Extract user ID from email
     * 
     * @param email Email address (e.g., user123@taxrakshak.in)
     * @return User ID
     */
    public Long extractUserId(String email) {
        if (!isSystemEmail(email)) {
            throw new IllegalArgumentException("Not a system email: " + email);
        }
        
        String localPart = email.substring(0, email.indexOf("@"));
        
        if (useHash) {
            // For hash-based emails, we need to look up from database
            // This will be handled by the caller
            return null;
        } else {
            // Extract ID from "user123" format
            return Long.parseLong(localPart.replace("user", ""));
        }
    }

    /**
     * Generate short hash from user ID for privacy
     */
    private String generateHash(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes());
            String encoded = Base64.getUrlEncoder().withoutPadding().encodeToString(hash);
            // Take first 8 characters for short, readable hash
            return encoded.substring(0, 8).toLowerCase();
        } catch (NoSuchAlgorithmException e) {
            log.error("SHA-256 not available", e);
            return "user" + input;
        }
    }

    /**
     * Get email domain
     */
    public String getEmailDomain() {
        return emailDomain;
    }

    /**
     * Get full instructions for user
     */
    public String getInstructions(User user) {
        String userEmail = generateUserEmail(user);
        
        return String.format(
            "📧 Magic Forward Feature\n\n" +
            "Simply forward your tax documents to:\n" +
            "%s\n\n" +
            "Supported Documents:\n" +
            "• Form-16 (PDF)\n" +
            "• Payslips (PDF)\n" +
            "• AIS/TIS (PDF or JSON)\n" +
            "• Capital Gains Statements\n\n" +
            "We'll automatically:\n" +
            "✓ Detect document type\n" +
            "✓ Extract all fields\n" +
            "✓ Notify you when ready\n" +
            "✓ Make data available in dashboard\n\n" +
            "⚡ It's that simple!",
            userEmail
        );
    }
}

