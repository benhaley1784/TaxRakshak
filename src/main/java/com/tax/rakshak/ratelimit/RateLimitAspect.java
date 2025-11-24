package com.tax.rakshak.ratelimit;

import com.tax.rakshak.common.response.BaseResponse;
import com.tax.rakshak.user.User;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * AOP Aspect for rate limiting using Bucket4j
 * 
 * Intercepts methods annotated with @RateLimited and applies rate limiting
 */
@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class RateLimitAspect {

    private final Bucket4jRateLimitService rateLimitService;

    @Around("@annotation(rateLimited)")
    public Object applyRateLimit(ProceedingJoinPoint joinPoint, RateLimited rateLimited) throws Throwable {
        // Get current user
        User user = getCurrentUser();
        
        // Get request info
        HttpServletRequest request = getCurrentRequest();
        String ipAddress = getClientIP(request);
        String methodName = joinPoint.getSignature().toShortString();
        
        // Build rate limit key
        String rateLimitKey = buildRateLimitKey(rateLimited, methodName, user, ipAddress);
        
        // Bot detection for Indian IPs
        if (rateLimitService.isBot(ipAddress, rateLimitKey, rateLimited.type())) {
            log.warn("🚫 Bot blocked: IP={}, method={}", ipAddress, methodName);
            return BaseResponse.error(
                "Too many requests. Please try again later.",
                new BaseResponse.ErrorDetails(
                    "RATE_LIMIT_EXCEEDED",
                    "Bot detected: High request rate from Indian IP",
                    "Please wait before making another request"
                )
            );
        }
        
        // Check rate limit
        boolean allowed = rateLimitService.tryConsume(rateLimitKey, rateLimited.type(), user);
        
        if (!allowed) {
            long availableTokens = rateLimitService.getAvailableTokens(rateLimitKey, rateLimited.type(), user);
            
            String message = switch (rateLimited.type()) {
                case DOCUMENT_UPLOAD -> String.format(
                    "Document upload limit exceeded. %d uploads remaining. Upgrade to PRO for 100 uploads/hour.",
                    availableTokens
                );
                case ITR_FILING -> String.format(
                    "ITR filing limit exceeded. %d filings remaining today. Upgrade to PRO for unlimited filings.",
                    availableTokens
                );
                case API_REQUEST -> String.format(
                    "API rate limit exceeded. %d requests remaining. Upgrade to PRO for 1000 requests/hour.",
                    availableTokens
                );
                default -> "Rate limit exceeded. Please try again later.";
            };
            
            log.warn("🚫 Rate limit exceeded: user={}, type={}, method={}, remaining={}", 
                    user != null ? user.getId() : "anonymous", 
                    rateLimited.type(), 
                    methodName,
                    availableTokens);
            
            return BaseResponse.error(
                message,
                new BaseResponse.ErrorDetails(
                    "RATE_LIMIT_EXCEEDED",
                    "Too many requests",
                    "Please wait before making another request or upgrade to PRO"
                )
            );
        }
        
        // Proceed with method execution
        try {
            return joinPoint.proceed();
        } catch (Exception e) {
            log.error("Error in rate-limited method: {}", methodName, e);
            throw e;
        }
    }

    /**
     * Get current authenticated user
     */
    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof User) {
            return (User) authentication.getPrincipal();
        }
        return null;
    }

    /**
     * Get current HTTP request
     */
    private HttpServletRequest getCurrentRequest() {
        ServletRequestAttributes attributes = 
            (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        return attributes != null ? attributes.getRequest() : null;
    }

    /**
     * Get client IP address
     */
    private String getClientIP(HttpServletRequest request) {
        if (request == null) {
            return "unknown";
        }
        
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        
        // Handle multiple IPs (X-Forwarded-For can contain multiple IPs)
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        
        return ip;
    }

    /**
     * Build rate limit key
     */
    private String buildRateLimitKey(RateLimited rateLimited, String methodName, User user, String ipAddress) {
        if (!rateLimited.key().isEmpty()) {
            return rateLimited.key();
        }
        
        String userId = user != null ? user.getId().toString() : "anonymous";
        return String.format("%s:%s:%s", methodName, userId, ipAddress);
    }
}

