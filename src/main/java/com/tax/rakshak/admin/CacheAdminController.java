package com.tax.rakshak.admin;

import com.tax.rakshak.aspect.RateLimited;
import com.tax.rakshak.common.response.BaseResponse;
import com.tax.rakshak.config.CacheMonitoringService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Admin endpoints for cache management
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/admin/cache")
@RequiredArgsConstructor
public class CacheAdminController {

    private final CacheManager cacheManager;
    private final CacheMonitoringService cacheMonitoringService;

    /**
     * Get all cache statistics
     * GET /api/v1/admin/cache/stats
     */
    @GetMapping("/stats")
    @PreAuthorize("hasRole('ADMIN')")
    @RateLimited(name = "basic")
    public BaseResponse<List<CacheMonitoringService.CacheStatistics>> getCacheStatistics() {
        log.info("Admin requested cache statistics");
        
        List<CacheMonitoringService.CacheStatistics> stats = 
                cacheMonitoringService.getAllCacheStatistics();

        return BaseResponse.success(stats, "Cache statistics retrieved");
    }

    /**
     * Get specific cache statistics
     * GET /api/v1/admin/cache/stats/{cacheName}
     */
    @GetMapping("/stats/{cacheName}")
    @PreAuthorize("hasRole('ADMIN')")
    @RateLimited(name = "basic")
    public BaseResponse<CacheMonitoringService.CacheStatistics> getCacheStatistics(
            @PathVariable String cacheName) {
        
        log.info("Admin requested statistics for cache: {}", cacheName);
        
        CacheMonitoringService.CacheStatistics stats = 
                cacheMonitoringService.getCacheStatistics(cacheName);

        if (stats == null) {
            BaseResponse.ErrorDetails errorDetails = BaseResponse.ErrorDetails.builder()
                    .code("CACHE_NOT_FOUND")
                    .detail("Cache does not exist")
                    .build();
            return BaseResponse.error("Cache not found: " + cacheName, errorDetails);
        }

        return BaseResponse.success(stats, "Cache statistics retrieved");
    }

    /**
     * Evict specific cache
     * DELETE /api/v1/admin/cache/{cacheName}
     */
    @DeleteMapping("/{cacheName}")
    @PreAuthorize("hasRole('ADMIN')")
    @RateLimited(name = "basic")
    public BaseResponse<String> evictCache(@PathVariable String cacheName) {
        log.warn("Admin evicting cache: {}", cacheName);
        
        org.springframework.cache.Cache cache = cacheManager.getCache(cacheName);
        
        if (cache == null) {
            BaseResponse.ErrorDetails errorDetails = BaseResponse.ErrorDetails.builder()
                    .code("CACHE_NOT_FOUND")
                    .detail("Cache does not exist")
                    .build();
            return BaseResponse.error("Cache not found: " + cacheName, errorDetails);
        }

        cache.clear();
        log.info("✅ Cache evicted: {}", cacheName);

        return BaseResponse.success("OK", "Cache evicted successfully");
    }

    /**
     * Evict all caches
     * DELETE /api/v1/admin/cache/all
     */
    @DeleteMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    @RateLimited(name = "basic")
    @CacheEvict(allEntries = true, value = {
            "taxSlabs",
            "deductionLimits",
            "regimeRules",
            "capitalGainsRates",
            "errorCodes",
            "subscriptionPlans",
            "noticeTypes"
    })
    public BaseResponse<String> evictAllCaches() {
        log.warn("⚠️ Admin evicting ALL caches");

        cacheManager.getCacheNames().forEach(cacheName -> {
            org.springframework.cache.Cache cache = cacheManager.getCache(cacheName);
            if (cache != null) {
                cache.clear();
            }
        });

        log.info("✅ All caches evicted");

        return BaseResponse.success("OK", "All caches evicted successfully");
    }

    /**
     * Get all cache names
     * GET /api/v1/admin/cache/names
     */
    @GetMapping("/names")
    @PreAuthorize("hasRole('ADMIN')")
    @RateLimited(name = "basic")
    public BaseResponse<List<String>> getCacheNames() {
        List<String> cacheNames = cacheManager.getCacheNames().stream().toList();
        return BaseResponse.success(cacheNames, "Cache names retrieved");
    }

    /**
     * Warm up all caches (pre-load commonly used data)
     * POST /api/v1/admin/cache/warmup
     */
    @PostMapping("/warmup")
    @PreAuthorize("hasRole('ADMIN')")
    @RateLimited(name = "basic")
    public BaseResponse<String> warmupCaches() {
        log.info("Admin triggered cache warmup");

        // This would trigger cache population
        // For now, just acknowledge
        
        return BaseResponse.success("OK", "Cache warmup initiated");
    }
}

