package com.tax.rakshak.auth;

import com.tax.rakshak.auth.dto.*;
import com.tax.rakshak.exception.BusinessException;
import com.tax.rakshak.security.JwtService;
import com.tax.rakshak.service.BruteForceProtectionService;
import com.tax.rakshak.service.RedisOtpService;
import com.tax.rakshak.service.SmsService;
import com.tax.rakshak.user.User;
import com.tax.rakshak.user.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

/**
 * Enhanced Authentication Service with Redis OTP and brute force protection
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EnhancedAuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final RedisOtpService redisOtpService;
    private final SmsService smsService;
    private final BruteForceProtectionService bruteForceProtection;

    /**
     * Step 1: Register user and send OTP
     */
    @Transactional
    public String registerWithPhone(PhoneRegisterRequest request, String ipAddress) {
        log.info("Registration attempt for phone: {}", maskPhone(request.getPhoneNumber()));

        // Check brute force protection
        bruteForceProtection.checkOtpBlocked(request.getPhoneNumber(), ipAddress);

        // Validate uniqueness
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new BusinessException("Username already exists", "USERNAME_EXISTS");
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException("Email already exists", "EMAIL_EXISTS");
        }
        if (userRepository.existsByPhoneNumber(request.getPhoneNumber())) {
            throw new BusinessException("Phone number already exists", "PHONE_EXISTS");
        }

        // Create pending user
        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .phoneNumber(request.getPhoneNumber())
                .password(passwordEncoder.encode(request.getPassword()))
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .roles(Set.of(User.Role.USER))
                .status(User.UserStatus.PENDING)
                .enabled(false)
                .otpVerified(false)
                .build();

        userRepository.save(user);

        // Generate and send OTP
        String otp = redisOtpService.generateOtp(request.getPhoneNumber());
        smsService.sendOtp(request.getPhoneNumber(), otp);

        // Record OTP request for brute force protection
        bruteForceProtection.recordOtpRequest(request.getPhoneNumber(), ipAddress);

        log.info("User registered successfully. OTP sent to: {}", maskPhone(request.getPhoneNumber()));
        return "OTP sent successfully to " + maskPhone(request.getPhoneNumber());
    }

    /**
     * Step 2: Verify OTP and activate account
     */
    @Transactional
    public AuthResponse verifyOtpAndActivate(VerifyOtpRequest request) {
        log.info("OTP verification attempt for phone: {}", maskPhone(request.getPhoneNumber()));

        // Find user
        User user = userRepository.findByPhoneNumber(request.getPhoneNumber())
                .orElseThrow(() -> new BusinessException("User not found", "USER_NOT_FOUND"));

        // Verify OTP from Redis
        boolean verified = redisOtpService.verifyOtp(request.getPhoneNumber(), request.getOtp());

        if (!verified) {
            throw new BusinessException("Invalid OTP", "INVALID_OTP");
        }

        // Activate user account
        user.activateAccount();
        userRepository.save(user);

        // Generate tokens
        String accessToken = jwtService.generateToken(user);
        String refreshToken = jwtService.generateRefreshToken(user);

        log.info("User activated successfully: {}", user.getUsername());

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(jwtService.getExpirationTime())
                .username(user.getUsername())
                .email(user.getEmail())
                .build();
    }

    /**
     * Login with phone and password
     */
    @Transactional
    public AuthResponse loginWithPhone(PhoneLoginRequest request, String ipAddress) {
        log.info("Login attempt for phone: {}", maskPhone(request.getPhoneNumber()));

        // Check brute force protection
        bruteForceProtection.checkLoginBlocked(request.getPhoneNumber());

        // Find user
        User user = userRepository.findByPhoneNumber(request.getPhoneNumber())
                .orElseThrow(() -> {
                    bruteForceProtection.recordLoginAttempt(request.getPhoneNumber());
                    return new BusinessException("Invalid credentials", "INVALID_CREDENTIALS");
                });

        try {
            // Authenticate
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            user.getUsername(),
                            request.getPassword()
                    )
            );

            // Reset failed attempts
            user.resetFailedLoginAttempts();
            user.updateLastLogin(ipAddress);
            userRepository.save(user);
            
            bruteForceProtection.resetLoginAttempts(request.getPhoneNumber());

            // Generate tokens
            String accessToken = jwtService.generateToken(user);
            String refreshToken = jwtService.generateRefreshToken(user);

            log.info("User logged in successfully: {}", user.getUsername());

            return AuthResponse.builder()
                    .accessToken(accessToken)
                    .refreshToken(refreshToken)
                    .tokenType("Bearer")
                    .expiresIn(jwtService.getExpirationTime())
                    .username(user.getUsername())
                    .email(user.getEmail())
                    .build();

        } catch (BadCredentialsException e) {
            // Record failed attempt
            user.incrementFailedLoginAttempts();
            userRepository.save(user);
            
            bruteForceProtection.recordLoginAttempt(request.getPhoneNumber());
            
            throw new BusinessException("Invalid credentials", "INVALID_CREDENTIALS");
        }
    }


    /**
     * Refresh access token
     */
    public AuthResponse refreshToken(RefreshTokenRequest request) {
        log.info("Token refresh attempt");

        try {
            // Extract username from refresh token
            String username = jwtService.extractUsername(request.getRefreshToken());

            // Find user
            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new BusinessException("User not found", "USER_NOT_FOUND"));

            // Validate refresh token
            if (!jwtService.isTokenValid(request.getRefreshToken(), user)) {
                throw new BusinessException("Invalid refresh token", "INVALID_REFRESH_TOKEN");
            }

            // Generate new access token
            String newAccessToken = jwtService.generateToken(user);

            log.info("Token refreshed successfully for user: {}", username);

            return AuthResponse.builder()
                    .accessToken(newAccessToken)
                    .refreshToken(request.getRefreshToken())
                    .tokenType("Bearer")
                    .expiresIn(jwtService.getExpirationTime())
                    .username(user.getUsername())
                    .email(user.getEmail())
                    .build();

        } catch (Exception e) {
            log.error("Token refresh failed: {}", e.getMessage());
            throw new BusinessException("Invalid refresh token", "INVALID_REFRESH_TOKEN");
        }
    }

    /**
     * Resend OTP
     */
    public String resendOtp(String phoneNumber, String ipAddress) {
        log.info("OTP resend request for phone: {}", maskPhone(phoneNumber));

        // Check brute force protection
        bruteForceProtection.checkOtpBlocked(phoneNumber, ipAddress);

        // Verify user exists
        userRepository.findByPhoneNumber(phoneNumber)
                .orElseThrow(() -> new BusinessException("User not found", "USER_NOT_FOUND"));

        // Generate new OTP
        String otp = redisOtpService.generateOtp(phoneNumber);
        smsService.sendOtp(phoneNumber, otp);

        // Record OTP request
        bruteForceProtection.recordOtpRequest(phoneNumber, ipAddress);

        log.info("OTP resent successfully to: {}", maskPhone(phoneNumber));
        return "OTP resent successfully";
    }

  /**
   * Resend OTP
   */
  public String sendOtp(PhoneLoginRequest request, String ipAddress) {
    log.info("OTP send request for phone: {}", maskPhone(request.getPhoneNumber()));

    // Check brute force protection
    bruteForceProtection.checkOtpBlocked(request.getPhoneNumber(), ipAddress);

    // Verify user exists
    userRepository.findByPhoneNumber(request.getPhoneNumber())
      .orElseThrow(() -> new BusinessException("User not found", "USER_NOT_FOUND"));

    // Generate new OTP
    String otp = redisOtpService.generateOtp(request.getPhoneNumber());
    smsService.sendOtp(request.getPhoneNumber(), otp);

    // Record OTP request
    bruteForceProtection.recordOtpRequest(request.getPhoneNumber(), ipAddress);

    log.info("OTP sent successfully to: {}", maskPhone(request.getPhoneNumber()));
    return "OTP sent successfully";
  }

    /**
     * Mask phone number for logging
     */
    private String maskPhone(String phone) {
        if (phone == null || phone.length() < 4) {
            return "****";
        }
        return "******" + phone.substring(phone.length() - 4);
    }
}
