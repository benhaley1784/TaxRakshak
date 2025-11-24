package com.tax.rakshak.email;

import com.tax.rakshak.common.response.BaseResponse;
import com.tax.rakshak.document.Document;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

/**
 * Webhook controller for Mailgun/SendGrid inbound email parsing
 * Receives parsed emails from external services
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/webhooks/email")
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.email.receive.method", havingValue = "webhook", matchIfMissing = true)
public class EmailWebhookController {

    private final EmailForwardService emailForwardService;

    /**
     * Mailgun inbound webhook
     * POST /api/v1/webhooks/email/mailgun
     */
    @PostMapping("/mailgun")
    public ResponseEntity<BaseResponse<String>> handleMailgunWebhook(
            @RequestParam("recipient") String recipient,
            @RequestParam("sender") String sender,
            @RequestParam("subject") String subject,
            @RequestParam(value = "attachment-count", defaultValue = "0") int attachmentCount,
            @RequestParam(required = false) List<MultipartFile> attachments) {

        log.info("Received Mailgun webhook: From={}, To={}, Subject={}, Attachments={}", 
                sender, recipient, subject, attachmentCount);

        try {
            // Convert MultipartFile to EmailAttachment
            List<EmailForwardService.EmailAttachment> emailAttachments = new ArrayList<>();
            
            if (attachments != null) {
                for (MultipartFile file : attachments) {
                    emailAttachments.add(new EmailForwardService.EmailAttachment(
                            file.getOriginalFilename(),
                            file.getContentType(),
                            file.getBytes()
                    ));
                }
            }

            // Process email
            List<Document> documents = emailForwardService.processForwardedEmail(
                    recipient, sender, subject, emailAttachments
            );

            log.info("Mailgun webhook processed: created {} documents", documents.size());

            return ResponseEntity.ok(BaseResponse.success(
                    String.format("Processed successfully. Created %d documents.", documents.size())
            ));

        } catch (Exception e) {
            log.error("Error processing Mailgun webhook", e);
            return ResponseEntity.ok(BaseResponse.error("Error processing email"));
        }
    }

    /**
     * SendGrid inbound webhook
     * POST /api/v1/webhooks/email/sendgrid
     */
    @PostMapping("/sendgrid")
    public ResponseEntity<BaseResponse<String>> handleSendGridWebhook(
            @RequestParam("to") String to,
            @RequestParam("from") String from,
            @RequestParam("subject") String subject,
            @RequestParam(value = "attachment-info", required = false) String attachmentInfo,
            @RequestParam(required = false) List<MultipartFile> attachments) {

        log.info("Received SendGrid webhook: From={}, To={}, Subject={}", from, to, subject);

        try {
            // Convert MultipartFile to EmailAttachment
            List<EmailForwardService.EmailAttachment> emailAttachments = new ArrayList<>();
            
            if (attachments != null) {
                for (MultipartFile file : attachments) {
                    emailAttachments.add(new EmailForwardService.EmailAttachment(
                            file.getOriginalFilename(),
                            file.getContentType(),
                            file.getBytes()
                    ));
                }
            }

            // Process email
            List<Document> documents = emailForwardService.processForwardedEmail(
                    to, from, subject, emailAttachments
            );

            log.info("SendGrid webhook processed: created {} documents", documents.size());

            return ResponseEntity.ok(BaseResponse.success(
                    String.format("Processed successfully. Created %d documents.", documents.size())
            ));

        } catch (Exception e) {
            log.error("Error processing SendGrid webhook", e);
            return ResponseEntity.ok(BaseResponse.error("Error processing email"));
        }
    }

    /**
     * Generic webhook endpoint for testing
     * POST /api/v1/webhooks/email/generic
     */
    @PostMapping("/generic")
    public ResponseEntity<BaseResponse<String>> handleGenericWebhook(
            @RequestParam("to") String to,
            @RequestParam("from") String from,
            @RequestParam("subject") String subject,
            @RequestParam(required = false) List<MultipartFile> attachments) {

        log.info("Received generic webhook: From={}, To={}, Subject={}", from, to, subject);

        try {
            // Convert MultipartFile to EmailAttachment
            List<EmailForwardService.EmailAttachment> emailAttachments = new ArrayList<>();
            
            if (attachments != null) {
                for (MultipartFile file : attachments) {
                    emailAttachments.add(new EmailForwardService.EmailAttachment(
                            file.getOriginalFilename(),
                            file.getContentType(),
                            file.getBytes()
                    ));
                }
            }

            // Process email
            List<Document> documents = emailForwardService.processForwardedEmail(
                    to, from, subject, emailAttachments
            );

            log.info("Generic webhook processed: created {} documents", documents.size());

            return ResponseEntity.ok(BaseResponse.success(
                    String.format("Processed successfully. Created %d documents.", documents.size())
            ));

        } catch (Exception e) {
            log.error("Error processing generic webhook", e);
            return ResponseEntity.ok(BaseResponse.error("Error processing email"));
        }
    }

    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    public ResponseEntity<BaseResponse<String>> healthCheck() {
        return ResponseEntity.ok(BaseResponse.success("Email webhook endpoint is healthy"));
    }
}

