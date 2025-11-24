package com.tax.rakshak.auth;

import com.tax.rakshak.ratelimit.RateLimited;
import com.tax.rakshak.ratelimit.RateLimitType;
import com.tax.rakshak.auth.dto.*;
import com.tax.rakshak.common.response.BaseResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * Authentication Controller
 * Handles user registration, login, OTP verification, and token refresh
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "1. Authentication", description = "🔐 User registration, login, OTP verification, and token refresh")
public class AuthController {

    private final EnhancedAuthService authService;

    /**
     * Register new user with phone number + OTP flow
     * POST /api/v1/auth/register
     */
    @PostMapping("/register")
    @RateLimited(type = RateLimitType.OTP_REQUEST, checkSubscription = false)
    @Operation(
        summary = "Register new user",
        description = "Register with phone number and receive OTP for verification. " +
                     "OTP will be sent via SMS (or shown in logs for mock mode)."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200", 
            description = "OTP sent successfully",
            content = @Content(schema = @Schema(implementation = BaseResponse.class))
        ),
        @ApiResponse(
            responseCode = "400", 
            description = "Invalid phone number or user already exists"
        ),
        @ApiResponse(
            responseCode = "429", 
            description = "Too many OTP requests"
        )
    })
    public BaseResponse<String> registerWithPhone(@Valid @RequestBody PhoneRegisterRequest request,
                                                  HttpServletRequest httpRequest) {
        log.info("Phone registration request for: {}", request.getPhoneNumber());
        authService.registerWithPhone(request,httpRequest.getRemoteAddr());
        return BaseResponse.success("OTP sent successfully", "OTP sent to " + request.getPhoneNumber());
    }

    /**
     * Verify OTP and complete registration
     * POST /api/v1/auth/verify-otp
     */
    @PostMapping("/verify-otp")
    @RateLimited(type = RateLimitType.OTP_REQUEST, checkSubscription = false)
    @Operation(
        summary = "Verify OTP and complete registration",
        description = "Verify the OTP received via SMS and get JWT access & refresh tokens."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "OTP verified successfully",
            content = @Content(schema = @Schema(implementation = AuthResponse.class))
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Invalid OTP or OTP expired"
        ),
        @ApiResponse(
            responseCode = "429",
            description = "Too many verification attempts"
        )
    })
    public BaseResponse<AuthResponse> verifyOtp(@Valid @RequestBody VerifyOtpRequest request) {
        log.info("OTP verification request for: {}", request.getPhoneNumber());
        AuthResponse response = authService.verifyOtpAndActivate(request);
        return BaseResponse.success(response, "Login successful");
    }

    /**
     * Login with phone number (sends OTP)
     * POST /api/v1/auth/login
     */
    @PostMapping("/login")
    @RateLimited(type = RateLimitType.LOGIN_ATTEMPT, checkSubscription = false)
    @Operation(
        summary = "Login with phone number",
        description = "Send OTP to registered phone number for authentication."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "OTP sent successfully"
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Phone number not registered"
        ),
        @ApiResponse(
            responseCode = "429",
            description = "Too many login attempts"
        )
    })
    public BaseResponse<String> loginWithPhone(@Valid @RequestBody PhoneLoginRequest request, HttpServletRequest httpRequest) {
        log.info("Phone login request for: {}", request.getPhoneNumber());
        authService.sendOtp(request,httpRequest.getRemoteAddr());
        return BaseResponse.success("OTP sent successfully", "OTP sent to " + request.getPhoneNumber());
    }

    /**
     * Refresh JWT access token
     * POST /api/v1/auth/refresh-token
     */
    @PostMapping("/refresh-token")
    @RateLimited(name = "basic")
    @Operation(
        summary = "Refresh JWT access token",
        description = "Get a new access token using the refresh token. " +
                     "Use this when the access token expires (24 hours)."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Token refreshed successfully",
            content = @Content(schema = @Schema(implementation = AuthResponse.class))
        ),
        @ApiResponse(
            responseCode = "401",
            description = "Invalid or expired refresh token"
        )
    })
    public BaseResponse<AuthResponse> refreshToken(@Valid @RequestBody RefreshTokenRequest request) {
        log.info("Token refresh request");
        AuthResponse response = authService.refreshToken(request);
        return BaseResponse.success(response, "Token refreshed successfully");
    }

    /**
     * Legacy username/password login (for testing/backward compatibility)
     * POST /api/v1/auth/login/legacy
     */
    @PostMapping("/login/legacy")
    @RateLimited(name = "basic")
    @Operation(
        summary = "Legacy username/password login",
        description = "Traditional login with username and password. " +
                     "For testing purposes only. Use phone-based login in production."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Login successful",
            content = @Content(schema = @Schema(implementation = AuthResponse.class))
        ),
        @ApiResponse(
            responseCode = "401",
            description = "Invalid credentials"
        )
    })
    public BaseResponse<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        log.info("Legacy login request for user: {}", request.getUsername());
        // This would use a different auth service method for username/password
        return BaseResponse.error("Legacy login not implemented. Use phone-based login.",
                new BaseResponse.ErrorDetails("NOT_IMPLEMENTED", 
                        "Use /api/v1/auth/login with phone number instead", null));
    }
}
