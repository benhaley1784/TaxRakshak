package com.tax.rakshak.ratelimit;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Annotation to mark methods/endpoints for rate limiting
 * 
 * Usage:
 * <pre>
 * {@code
 * @RateLimited(type = RateLimitType.DOCUMENT_UPLOAD)
 * public BaseResponse<DocumentResponse> uploadDocument(...) {
 *     // ...
 * }
 * }
 * </pre>
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface RateLimited {
    
    /**
     * Type of rate limit to apply
     */
    RateLimitType type() default RateLimitType.API_REQUEST;
    
    /**
     * Custom rate limit key (optional)
     * If not specified, uses method name + user ID
     */
    String key() default "";
    
    /**
     * Rate limit name (for Resilience4j compatibility)
     * Maps to rate limiter configuration name
     */
    String name() default "default";
    
    /**
     * Whether to check user subscription level
     * If true, applies different limits for FREE vs PRO users
     */
    boolean checkSubscription() default true;
    
    /**
     * Whether to rate limit by IP address
     */
    boolean byIp() default false;
}

