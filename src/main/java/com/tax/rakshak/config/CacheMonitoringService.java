package com.tax.rakshak.config;

import com.github.benmanes.caffeine.cache.stats.CacheStats;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.cache.caffeine.CaffeineCache;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

/**
 * Service to monitor cache performance and statistics
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CacheMonitoringService {

    private final CacheManager cacheManager;

    /**
     * Log cache statistics every hour
     */
    @Scheduled(fixedRate = 3600000)  // Every hour
    public void logCacheStatistics() {
        log.info("📊 ===== CACHE STATISTICS =====");

        cacheManager.getCacheNames().forEach(cacheName -> {
            Cache cache = cacheManager.getCache(cacheName);
            
            if (cache instanceof CaffeineCache caffeineCache) {
                com.github.benmanes.caffeine.cache.Cache<Object, Object> nativeCache = 
                        caffeineCache.getNativeCache();
                
                CacheStats stats = nativeCache.stats();
                
                long hitCount = stats.hitCount();
                long missCount = stats.missCount();
                long requestCount = hitCount + missCount;
                double hitRate = requestCount > 0 ? (double) hitCount / requestCount * 100 : 0;

                log.info("📈 Cache: {} | Hits: {} | Misses: {} | Hit Rate: {:.2f}% | Size: {}",
                        cacheName,
                        hitCount,
                        missCount,
                        hitRate,
                        nativeCache.estimatedSize());

                // Warn if hit rate is low
                if (requestCount > 100 && hitRate < 50) {
                    log.warn("⚠️ Low cache hit rate for {}: {:.2f}%", cacheName, hitRate);
                }
            }
        });

        log.info("📊 ===========================");
    }

    /**
     * Get cache statistics for admin dashboard
     */
    public CacheStatistics getCacheStatistics(String cacheName) {
        Cache cache = cacheManager.getCache(cacheName);
        
        if (cache instanceof CaffeineCache caffeineCache) {
            com.github.benmanes.caffeine.cache.Cache<Object, Object> nativeCache = 
                    caffeineCache.getNativeCache();
            
            CacheStats stats = nativeCache.stats();
            
            long hitCount = stats.hitCount();
            long missCount = stats.missCount();
            long requestCount = hitCount + missCount;
            double hitRate = requestCount > 0 ? (double) hitCount / requestCount * 100 : 0;

            return new CacheStatistics(
                    cacheName,
                    hitCount,
                    missCount,
                    hitRate,
                    nativeCache.estimatedSize(),
                    stats.evictionCount(),
                    stats.loadSuccessCount(),
                    stats.loadFailureCount()
            );
        }

        return null;
    }

    /**
     * Get all cache statistics
     */
    public java.util.List<CacheStatistics> getAllCacheStatistics() {
        return cacheManager.getCacheNames().stream()
                .map(this::getCacheStatistics)
                .filter(java.util.Objects::nonNull)
                .toList();
    }

    public record CacheStatistics(
            String name,
            long hitCount,
            long missCount,
            double hitRate,
            long size,
            long evictionCount,
            long loadSuccessCount,
            long loadFailureCount
    ) {}
}

