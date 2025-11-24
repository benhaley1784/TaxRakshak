package com.tax.rakshak.config;

import io.lettuce.core.RedisClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Bucket4j configuration for rate limiting
 * Redis is optional - service will fallback to in-memory if Redis is unavailable
 */
@Slf4j
@Configuration
public class Bucket4jConfig {

    @Value("${spring.data.redis.host:localhost}")
    private String redisHost;

    @Value("${spring.data.redis.port:6379}")
    private int redisPort;

    @Value("${spring.data.redis.password:}")
    private String redisPassword;

    /**
     * Create Redis client for Bucket4j (optional)
     * Only created if Redis is enabled and available
     */
    @Bean
    @ConditionalOnProperty(name = "app.rate-limit.redis.enabled", havingValue = "true", matchIfMissing = true)
    public RedisClient redisClient() {
        try {
            String redisUrl = String.format("redis://%s:%d", redisHost, redisPort);

            if (redisPassword != null && !redisPassword.isEmpty()) {
                redisUrl = String.format("redis://:%s@%s:%d", redisPassword, redisHost, redisPort);
            }

            log.info("✅ Bucket4j Redis client configured: {}", redisUrl.replace(redisPassword, "***"));

            return RedisClient.create(redisUrl);
        } catch (Exception e) {
            log.warn("⚠️ Failed to create Redis client, will use in-memory rate limiting: {}", e.getMessage());
            return null;
        }
    }
}