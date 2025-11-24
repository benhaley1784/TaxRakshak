package com.tax.rakshak.aspect;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Annotation to apply rate limiting to controller methods
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface RateLimited {
    
    /**
     * Name of the rate limiter configuration to use
     */
    String name() default "default";
    
    /**
     * Whether to rate limit by IP address
     */
    boolean byIp() default true;
}

