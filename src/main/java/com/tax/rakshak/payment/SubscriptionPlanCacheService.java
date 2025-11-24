package com.tax.rakshak.payment;

import com.tax.rakshak.config.CacheConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

/**
 * Cached subscription plans for instant retrieval
 */
@Slf4j
@Service
public class SubscriptionPlanCacheService {

    /**
     * Get all subscription plans (CACHED)
     */
    @Cacheable(value = CacheConfig.SUBSCRIPTION_PLANS, key = "'ALL_PLANS'")
    public List<SubscriptionPlan> getAllPlans() {
        log.info("🔥 Cache MISS: Loading all subscription plans");
        
        return Arrays.stream(SubscriptionPlan.values())
                .filter(plan -> plan != SubscriptionPlan.FREE)
                .toList();
    }

    /**
     * Get specific plan details (CACHED)
     */
    @Cacheable(value = CacheConfig.SUBSCRIPTION_PLANS, key = "#planName")
    public SubscriptionPlan getPlanByName(String planName) {
        log.info("🔥 Cache MISS: Loading subscription plan: {}", planName);
        
        try {
            return SubscriptionPlan.valueOf(planName);
        } catch (IllegalArgumentException e) {
            return SubscriptionPlan.FREE;
        }
    }
}

