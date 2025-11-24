package com.tax.rakshak.notification;

import com.tax.rakshak.document.Document;
import com.tax.rakshak.user.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Service for sending notifications to users
 * Supports WebSocket and Email notifications
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {

    private final SimpMessagingTemplate messagingTemplate;
    private final JavaMailSender mailSender;

    /**
     * Send notification when document processing is complete
     */
    @Async("notificationExecutor")
    public void sendProcessingCompleteNotification(User user, Document document, String result) {
        log.info("Sending processing complete notification to user: {}, document: {}", 
                user.getUsername(), document.getId());

        // Send WebSocket notification
        sendWebSocketNotification(user, document, result);

        // Send Email notification
        sendEmailNotification(user, document, result);
    }

    /**
     * Send WebSocket notification
     */
    private void sendWebSocketNotification(User user, Document document, String result) {
        try {
            Map<String, Object> notification = new HashMap<>();
            notification.put("type", "DOCUMENT_PROCESSED");
            notification.put("documentId", document.getId());
            notification.put("documentType", document.getDocumentType());
            notification.put("status", result);
            notification.put("message", getNotificationMessage(document, result));
            notification.put("timestamp", LocalDateTime.now().toString());

            // Send to user's private channel
            messagingTemplate.convertAndSendToUser(
                    user.getUsername(),
                    "/queue/notifications",
                    notification
            );

            log.info("WebSocket notification sent to user: {}", user.getUsername());
        } catch (Exception e) {
            log.error("Failed to send WebSocket notification: {}", e.getMessage(), e);
        }
    }

    /**
     * Send Email notification
     */
    private void sendEmailNotification(User user, Document document, String result) {
        try {
            if (user.getEmail() == null || user.getEmail().isEmpty()) {
                log.warn("User {} has no email address configured", user.getUsername());
                return;
            }

            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(user.getEmail());
            message.setSubject(getEmailSubject(document, result));
            message.setText(getEmailBody(user, document, result));
            message.setFrom("noreply@taxrakshak.com");

            mailSender.send(message);

            log.info("Email notification sent to: {}", user.getEmail());
        } catch (Exception e) {
            log.error("Failed to send email notification: {}", e.getMessage(), e);
        }
    }

    /**
     * Send processing failed notification
     */
    @Async("notificationExecutor")
    public void sendProcessingFailedNotification(User user, Document document, String error) {
        log.info("Sending processing failed notification to user: {}, document: {}", 
                user.getUsername(), document.getId());

        try {
            Map<String, Object> notification = new HashMap<>();
            notification.put("type", "DOCUMENT_PROCESSING_FAILED");
            notification.put("documentId", document.getId());
            notification.put("documentType", document.getDocumentType());
            notification.put("error", error);
            notification.put("message", "Processing failed for " + document.getDocumentType() + ". Please check the logs.");
            notification.put("timestamp", LocalDateTime.now().toString());

            messagingTemplate.convertAndSendToUser(
                    user.getUsername(),
                    "/queue/notifications",
                    notification
            );
        } catch (Exception e) {
            log.error("Failed to send failure notification: {}", e.getMessage(), e);
        }
    }

    /**
     * Get notification message based on document type and result
     */
    private String getNotificationMessage(Document document, String result) {
        String docType = document.getDocumentType() != null ? document.getDocumentType().toString() : "Document";
        
        switch (result) {
            case "SUCCESS":
                return String.format("Your %s is ready! Processing completed successfully.", docType);
            case "PARTIAL":
                return String.format("Your %s has been partially processed. Please review the data.", docType);
            case "FAILED":
                return String.format("Failed to process your %s. Please try again or upload a different file.", docType);
            default:
                return String.format("Your %s processing is %s.", docType, result.toLowerCase());
        }
    }

    /**
     * Get email subject
     */
    private String getEmailSubject(Document document, String result) {
        String docType = document.getDocumentType() != null ? document.getDocumentType().toString() : "Document";
        
        if ("SUCCESS".equals(result)) {
            return String.format("✅ Your %s is Ready - TaxRakshak", docType);
        } else if ("PARTIAL".equals(result)) {
            return String.format("⚠️ Your %s is Partially Processed - TaxRakshak", docType);
        } else {
            return String.format("❌ %s Processing Failed - TaxRakshak", docType);
        }
    }

    /**
     * Get email body
     */
    private String getEmailBody(User user, Document document, String result) {
        String docType = document.getDocumentType() != null ? document.getDocumentType().toString() : "Document";
        
        StringBuilder body = new StringBuilder();
        body.append(String.format("Dear %s,\n\n", user.getUsername()));
        
        if ("SUCCESS".equals(result)) {
            body.append(String.format("Great news! Your %s has been successfully processed.\n\n", docType));
            body.append("You can now view the extracted data in your dashboard:\n");
            body.append(String.format("https://taxrakshak.com/documents/%d\n\n", document.getId()));
            body.append("Key information extracted:\n");
            body.append(String.format("- Document Type: %s\n", docType));
            body.append(String.format("- Uploaded: %s\n", document.getUploadedAt()));
            body.append(String.format("- Processed: %s\n\n", LocalDateTime.now()));
        } else if ("PARTIAL".equals(result)) {
            body.append(String.format("Your %s has been partially processed.\n\n", docType));
            body.append("Some fields could not be extracted automatically. Please review and verify the data:\n");
            body.append(String.format("https://taxrakshak.com/documents/%d\n\n", document.getId()));
        } else {
            body.append(String.format("Unfortunately, we encountered an issue processing your %s.\n\n", docType));
            body.append("Please try:\n");
            body.append("1. Re-uploading the document\n");
            body.append("2. Ensuring the file is not corrupted\n");
            body.append("3. Checking if the file format is supported (PDF/JSON)\n\n");
        }
        
        body.append("If you need any assistance, please contact our support team.\n\n");
        body.append("Best regards,\n");
        body.append("TaxRakshak Team\n");
        body.append("https://taxrakshak.com\n");
        
        return body.toString();
    }

    /**
     * Send custom email notification
     */
    @Async("notificationExecutor")
    public void sendCustomEmail(User user, String subject, String body) {
        try {
            if (user.getEmail() == null || user.getEmail().isEmpty()) {
                log.warn("User {} has no email address configured", user.getUsername());
                return;
            }

            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(user.getEmail());
            message.setSubject(subject);
            message.setText(body);
            message.setFrom("noreply@taxrakshak.com");

            mailSender.send(message);

            log.info("Custom email sent to: {}", user.getEmail());
        } catch (Exception e) {
            log.error("Failed to send custom email: {}", e.getMessage(), e);
        }
    }

    /**
     * Send custom WebSocket notification
     */
    @Async("notificationExecutor")
    public void sendCustomWebSocketNotification(User user, String type, String message) {
        try {
            Map<String, Object> notification = new HashMap<>();
            notification.put("type", type);
            notification.put("message", message);
            notification.put("timestamp", LocalDateTime.now().toString());

            messagingTemplate.convertAndSendToUser(
                    user.getUsername(),
                    "/queue/notifications",
                    notification
            );

            log.info("Custom WebSocket notification sent to user: {}", user.getUsername());
        } catch (Exception e) {
            log.error("Failed to send custom WebSocket notification: {}", e.getMessage(), e);
        }
    }
}

