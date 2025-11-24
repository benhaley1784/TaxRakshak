package com.tax.rakshak.notice;

import com.tax.rakshak.config.CacheConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Cached notice types for instant lookup
 */
@Slf4j
@Service
public class NoticeTypeCacheService {

    /**
     * Get all notice types (CACHED)
     */
    @Cacheable(value = CacheConfig.NOTICE_TYPES, key = "'ALL_NOTICE_TYPES'")
    public List<NoticeType> getAllNoticeTypes() {
        log.info("🔥 Cache MISS: Loading all notice types");
        
        return Arrays.stream(NoticeType.values())
                .filter(type -> type != NoticeType.UNKNOWN)
                .collect(Collectors.toList());
    }

    /**
     * Get notice type by section (CACHED)
     */
    @Cacheable(value = CacheConfig.NOTICE_TYPES, key = "#section")
    public NoticeType getNoticeTypeBySection(String section) {
        log.info("🔥 Cache MISS: Loading notice type for section: {}", section);
        
        return NoticeType.fromSection(section);
    }

    /**
     * Get critical notice types (CACHED)
     */
    @Cacheable(value = CacheConfig.NOTICE_TYPES, key = "'CRITICAL_NOTICES'")
    public List<NoticeType> getCriticalNoticeTypes() {
        log.info("🔥 Cache MISS: Loading critical notice types");
        
        return Arrays.stream(NoticeType.values())
                .filter(type -> "CRITICAL".equals(type.getSeverity()))
                .collect(Collectors.toList());
    }
}

