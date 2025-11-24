package com.tax.rakshak.config;

import io.github.resilience4j.ratelimiter.RateLimiter;
import io.github.resilience4j.ratelimiter.RateLimiterRegistry;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

/**
 * Rate Limiter Configuration using Resilience4j
 * NOTE: This is for legacy support. Primary rate limiting uses Bucket4j.
 */
@Configuration
public class RateLimiterConfig {

    /**
     * Rate limiter registry with custom configurations
     */
    @Bean
    public RateLimiterRegistry rateLimiterRegistry() {
        // Default configuration
        io.github.resilience4j.ratelimiter.RateLimiterConfig defaultConfig = 
                io.github.resilience4j.ratelimiter.RateLimiterConfig.custom()
                .limitForPeriod(100)
                .limitRefreshPeriod(Duration.ofMinutes(1))
                .timeoutDuration(Duration.ZERO)
                .build();

        // Auth endpoint configuration (more restrictive)
        io.github.resilience4j.ratelimiter.RateLimiterConfig authConfig = 
                io.github.resilience4j.ratelimiter.RateLimiterConfig.custom()
                .limitForPeriod(5)
                .limitRefreshPeriod(Duration.ofMinutes(1))
                .timeoutDuration(Duration.ZERO)
                .build();

        // Create registry with default config (this sets the default)
        RateLimiterRegistry registry = RateLimiterRegistry.of(defaultConfig);
        
        // FIXED: Don't add "default" as a named config - it's already the default
        // Only add custom named configurations
        registry.addConfiguration("auth", authConfig);
        
        return registry;
    }

    /**
     * Default rate limiter bean
     * Uses the default configuration (no name needed)
     */
    @Bean
    public RateLimiter defaultRateLimiter(RateLimiterRegistry registry) {
        // Create a rate limiter with default config (no name = uses default)
        return registry.rateLimiter("defaultRateLimiter", registry.getDefaultConfig());
    }

    /**
     * Auth rate limiter bean (more restrictive)
     */
    @Bean
    public RateLimiter authRateLimiter(RateLimiterRegistry registry) {
        return registry.rateLimiter("auth");
    }
}