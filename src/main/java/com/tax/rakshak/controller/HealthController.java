package com.tax.rakshak.controller;

import com.tax.rakshak.common.response.BaseResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Health check controller
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/public")
@Tag(name = "20. Health & Monitoring", description = "🏥 System health checks and status endpoints")
public class HealthController {

    /**
     * Public health check endpoint
     */
    @GetMapping("/health")
    @Operation(
        summary = "Health check",
        description = "Check if the application is running and healthy. " +
                     "Returns application status, version, and timestamp."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Application is healthy",
            content = @Content(schema = @Schema(implementation = BaseResponse.class))
        )
    })
    public ResponseEntity<BaseResponse<Map<String, Object>>> health() {
        Map<String, Object> health = new HashMap<>();
        health.put("status", "UP");
        health.put("timestamp", LocalDateTime.now());
        health.put("application", "TaxRakshak");
        health.put("version", "1.0.0");
        
        return ResponseEntity.ok(BaseResponse.success(health, "Application is healthy"));
    }
}

