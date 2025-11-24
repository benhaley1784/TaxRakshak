package com.tax.rakshak.capitalgains;

import com.tax.rakshak.config.CacheConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Cached capital gains rates and rules
 */
@Slf4j
@Service
public class CapitalGainsCacheService {

    /**
     * Get STCG tax rate (CACHED)
     */
    @Cacheable(value = CacheConfig.CAPITAL_GAINS_RATES, key = "'STCG_EQUITY'")
    public BigDecimal getSTCGTaxRate() {
        log.info("🔥 Cache MISS: Loading STCG tax rate");
        return new BigDecimal("0.15");  // 15% for equity shares
    }

    /**
     * Get LTCG tax rate (CACHED)
     */
    @Cacheable(value = CacheConfig.CAPITAL_GAINS_RATES, key = "'LTCG_EQUITY'")
    public BigDecimal getLTCGTaxRate() {
        log.info("🔥 Cache MISS: Loading LTCG tax rate");
        return new BigDecimal("0.125");  // 12.5% above Rs. 1.25 lakh
    }

    /**
     * Get LTCG exemption limit (CACHED)
     */
    @Cacheable(value = CacheConfig.CAPITAL_GAINS_RATES, key = "'LTCG_EXEMPTION'")
    public BigDecimal getLTCGExemptionLimit() {
        log.info("🔥 Cache MISS: Loading LTCG exemption limit");
        return new BigDecimal("125000");  // Rs. 1.25 lakh per year
    }

    /**
     * Get grandfathering date (CACHED)
     */
    @Cacheable(value = CacheConfig.CAPITAL_GAINS_RATES, key = "'GRANDFATHERING_DATE'")
    public LocalDate getGrandfatheringDate() {
        log.info("🔥 Cache MISS: Loading grandfathering date");
        return LocalDate.of(2018, 2, 1);  // Feb 1, 2018
    }

    /**
     * Get STCG holding period in months (CACHED)
     */
    @Cacheable(value = CacheConfig.CAPITAL_GAINS_RATES, key = "'STCG_HOLDING_PERIOD'")
    public int getSTCGHoldingPeriodMonths() {
        log.info("🔥 Cache MISS: Loading STCG holding period");
        return 12;  // Less than 12 months = STCG
    }

    /**
     * Get STT rate for equity delivery (CACHED)
     */
    @Cacheable(value = CacheConfig.CAPITAL_GAINS_RATES, key = "'STT_DELIVERY'")
    public BigDecimal getSTTRateDelivery() {
        log.info("🔥 Cache MISS: Loading STT rate for delivery");
        return new BigDecimal("0.00025");  // 0.025% on sell side
    }

    /**
     * Get VDA (crypto) tax rate (CACHED)
     */
    @Cacheable(value = CacheConfig.CAPITAL_GAINS_RATES, key = "'VDA_TAX_RATE'")
    public BigDecimal getVDATaxRate() {
        log.info("🔥 Cache MISS: Loading VDA tax rate");
        return new BigDecimal("0.30");  // 30% flat tax
    }

    /**
     * Get VDA TDS rate (CACHED)
     */
    @Cacheable(value = CacheConfig.CAPITAL_GAINS_RATES, key = "'VDA_TDS_RATE'")
    public BigDecimal getVDATDSRate() {
        log.info("🔥 Cache MISS: Loading VDA TDS rate");
        return new BigDecimal("0.01");  // 1% TDS
    }
}

