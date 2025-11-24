package com.tax.rakshak.admin.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * DTO for system-wide statistics
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SystemStatisticsDto {

    // User statistics
    private Long totalUsers;
    private Long activeUsers;
    private Long blockedUsers;
    private Long newUsersToday;
    private Long newUsersThisWeek;
    private Long newUsersThisMonth;
    
    // Document statistics
    private Long totalDocuments;
    private Long documentsProcessedToday;
    private Long documentsProcessedThisWeek;
    private Long documentsProcessedThisMonth;
    private Long failedDocuments;
    private Long pendingDocuments;
    
    // Notice statistics
    private Long totalNotices;
    private Long criticalNotices;
    private Long pendingNotices;
    
    // Financial statistics
    private BigDecimal totalRevenue;
    private BigDecimal revenueToday;
    private BigDecimal revenueThisWeek;
    private BigDecimal revenueThisMonth;
    
    // System health
    private Double successRate;
    private Double averageProcessingTime;
    private Long errorCount24Hours;
}

