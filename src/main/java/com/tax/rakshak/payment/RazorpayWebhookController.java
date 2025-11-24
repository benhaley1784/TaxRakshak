package com.tax.rakshak.payment;

import com.tax.rakshak.common.response.BaseResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * REST API for Razorpay Webhooks
 * Public endpoint - no authentication required
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/webhooks/razorpay")
@RequiredArgsConstructor
public class RazorpayWebhookController {

    private final RazorpayWebhookHandler webhookHandler;

    /**
     * Handle Razorpay webhook
     * POST /api/v1/webhooks/razorpay
     */
    @PostMapping
    public BaseResponse<String> handleWebhook(
            @RequestBody String payload,
            @RequestHeader(value = "X-Razorpay-Signature", required = false) String signature) {

        log.info("Received Razorpay webhook");

        try {
            webhookHandler.handleWebhookEvent(payload, signature);
            
            return BaseResponse.success("OK", "Webhook processed successfully");

        } catch (Exception e) {
            log.error("Webhook processing failed", e);
            return BaseResponse.error("Webhook processing failed", 
                    new BaseResponse.ErrorDetails("WEBHOOK_ERROR", e.getMessage(), null));
        }
    }

    /**
     * Health check for webhook endpoint
     * GET /api/v1/webhooks/razorpay/health
     */
    @GetMapping("/health")
    public BaseResponse<String> health() {
        return BaseResponse.success("OK", "Webhook endpoint is operational");
    }
}

