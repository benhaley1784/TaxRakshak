package com.tax.rakshak.audit;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;

/**
 * Audit logging service using AOP
 * Logs all controller method calls
 */
@Slf4j
@Aspect
@Component
public class AuditLogService {

    /**
     * Pointcut for all controller methods
     */
    @Pointcut("within(@org.springframework.web.bind.annotation.RestController *)")
    public void controllerMethods() {}

    /**
     * Log successful method execution
     */
    @AfterReturning(pointcut = "controllerMethods()", returning = "result")
    public void logAfterReturning(JoinPoint joinPoint, Object result) {
        String username = getCurrentUsername();
        String method = joinPoint.getSignature().toShortString();
        String ipAddress = getClientIpAddress();
        
        log.info("AUDIT [SUCCESS] | User: {} | Method: {} | IP: {} | Time: {}", 
                username, method, ipAddress, LocalDateTime.now());
    }

    /**
     * Log failed method execution
     */
    @AfterThrowing(pointcut = "controllerMethods()", throwing = "exception")
    public void logAfterThrowing(JoinPoint joinPoint, Throwable exception) {
        String username = getCurrentUsername();
        String method = joinPoint.getSignature().toShortString();
        String ipAddress = getClientIpAddress();
        
        log.warn("AUDIT [FAILURE] | User: {} | Method: {} | IP: {} | Exception: {} | Time: {}", 
                username, method, ipAddress, exception.getClass().getSimpleName(), LocalDateTime.now());
    }

    /**
     * Get current authenticated username
     */
    private String getCurrentUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated() && 
            !"anonymousUser".equals(authentication.getPrincipal())) {
            return authentication.getName();
        }
        return "anonymous";
    }

    /**
     * Get client IP address
     */
    private String getClientIpAddress() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            String xForwardedFor = request.getHeader("X-Forwarded-For");
            if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
                return xForwardedFor.split(",")[0].trim();
            }
            return request.getRemoteAddr();
        }
        return "unknown";
    }

    /**
     * Manual log action method for explicit audit logging
     */
    public void logAction(String action) {
        String username = getCurrentUsername();
        String ipAddress = getClientIpAddress();
        log.info("AUDIT [ACTION] | User: {} | Action: {} | IP: {} | Time: {}", 
                username, action, ipAddress, LocalDateTime.now());
    }
}

