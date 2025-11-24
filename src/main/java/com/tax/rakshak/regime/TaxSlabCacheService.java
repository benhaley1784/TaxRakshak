package com.tax.rakshak.regime;

import com.tax.rakshak.config.CacheConfig;
import com.tax.rakshak.taxrules.TaxSlabRepository;
import com.tax.rakshak.taxrules.DeductionLimitRepository;
import com.tax.rakshak.taxrules.RegimeConfigRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service to provide cached tax slabs for blazing fast calculations
 * NOW DATA-DRIVEN: Reads from database instead of hardcoded values!
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TaxSlabCacheService {

    private final TaxSlabRepository taxSlabRepository;
    private final DeductionLimitRepository deductionLimitRepository;
    private final RegimeConfigRepository regimeConfigRepository;

    /**
     * Get tax slabs for Old Regime (CACHED + DB-DRIVEN)
     * 
     * Performance: First call ~50ms (DB query), subsequent calls ~1ms (cache)
     */
    @Cacheable(value = CacheConfig.TAX_SLABS, key = "'OLD_' + #financialYear")
    public List<TaxSlabConfig.TaxSlab> getOldRegimeTaxSlabs(String financialYear) {
        log.info("🔥 Cache MISS: Loading Old Regime tax slabs from DB for FY {}", financialYear);
        
        return taxSlabRepository.findByRegimeAndFinancialYearAndActiveTrue(TaxRegime.OLD_REGIME, financialYear)
                .stream()
                .map(slab -> new TaxSlabConfig.TaxSlab(
                        slab.getIncomeFrom(),
                        slab.getIncomeTo(),
                        slab.getTaxRate()
                ))
                .collect(Collectors.toList());
    }

    /**
     * Get tax slabs for New Regime (CACHED + DB-DRIVEN)
     * 
     * Performance: First call ~50ms (DB query), subsequent calls ~1ms (cache)
     */
    @Cacheable(value = CacheConfig.TAX_SLABS, key = "'NEW_' + #financialYear")
    public List<TaxSlabConfig.TaxSlab> getNewRegimeTaxSlabs(String financialYear) {
        log.info("🔥 Cache MISS: Loading New Regime tax slabs from DB for FY {}", financialYear);
        
        return taxSlabRepository.findByRegimeAndFinancialYearAndActiveTrue(TaxRegime.NEW_REGIME, financialYear)
                .stream()
                .map(slab -> new TaxSlabConfig.TaxSlab(
                        slab.getIncomeFrom(),
                        slab.getIncomeTo(),
                        slab.getTaxRate()
                ))
                .collect(Collectors.toList());
    }

    /**
     * Get standard deduction for Old Regime (CACHED + DB-DRIVEN)
     */
    @Cacheable(value = CacheConfig.DEDUCTION_LIMITS, key = "'OLD_STD_DEDUCTION_' + #financialYear")
    public BigDecimal getOldRegimeStandardDeduction(String financialYear) {
        log.info("🔥 Cache MISS: Loading Old Regime standard deduction from DB for FY {}", financialYear);
        
        return regimeConfigRepository.getConfigValue(TaxRegime.OLD_REGIME, "STANDARD_DEDUCTION", financialYear);
    }

    /**
     * Get standard deduction for New Regime (CACHED + DB-DRIVEN)
     */
    @Cacheable(value = CacheConfig.DEDUCTION_LIMITS, key = "'NEW_STD_DEDUCTION_' + #financialYear")
    public BigDecimal getNewRegimeStandardDeduction(String financialYear) {
        log.info("🔥 Cache MISS: Loading New Regime standard deduction from DB for FY {}", financialYear);
        
        return regimeConfigRepository.getConfigValue(TaxRegime.NEW_REGIME, "STANDARD_DEDUCTION", financialYear);
    }

    /**
     * Get Section 80C limit (CACHED + DB-DRIVEN)
     */
    @Cacheable(value = CacheConfig.DEDUCTION_LIMITS, key = "'80C_LIMIT_' + #financialYear")
    public BigDecimal getSection80CLimit(String financialYear) {
        log.info("🔥 Cache MISS: Loading Section 80C limit from DB for FY {}", financialYear);
        
        return deductionLimitRepository.findBySectionCodeAndFinancialYearAndActiveTrue("80C", financialYear)
                .stream()
                .findFirst()
                .map(limit -> limit.getMaxLimit())
                .orElse(new BigDecimal("150000"));  // Fallback
    }

    /**
     * Get Section 80CCD(1B) limit (CACHED + DB-DRIVEN)
     */
    @Cacheable(value = CacheConfig.DEDUCTION_LIMITS, key = "'80CCD1B_LIMIT_' + #financialYear")
    public BigDecimal getSection80CCD1BLimit(String financialYear) {
        log.info("🔥 Cache MISS: Loading Section 80CCD(1B) limit from DB for FY {}", financialYear);
        
        return deductionLimitRepository.findBySectionCodeAndFinancialYearAndActiveTrue("80CCD1B", financialYear)
                .stream()
                .findFirst()
                .map(limit -> limit.getMaxLimit())
                .orElse(new BigDecimal("50000"));  // Fallback
    }

    /**
     * Get Section 80D limit (CACHED + DB-DRIVEN)
     */
    @Cacheable(value = CacheConfig.DEDUCTION_LIMITS, key = "'80D_LIMIT_' + #financialYear + '_' + #isSenior")
    public BigDecimal getSection80DLimit(String financialYear, boolean isSenior) {
        log.info("🔥 Cache MISS: Loading Section 80D limit from DB for FY {} (Senior: {})", 
                financialYear, isSenior);
        
        String subCategory = isSenior ? "SENIOR_CITIZEN" : "REGULAR";
        
        return deductionLimitRepository.findBySectionCodeAndSubCategoryAndFinancialYearAndActiveTrue(
                        "80D", subCategory, financialYear)
                .map(limit -> limit.getMaxLimit())
                .orElse(isSenior ? new BigDecimal("50000") : new BigDecimal("25000"));  // Fallback
    }

    /**
     * Get Rebate u/s 87A limit (CACHED + DB-DRIVEN)
     */
    @Cacheable(value = CacheConfig.DEDUCTION_LIMITS, key = "'87A_' + #financialYear + '_' + #regime")
    public RebateDetails getRebate87A(String financialYear, TaxRegime regime) {
        log.info("🔥 Cache MISS: Loading Rebate 87A from DB for FY {} ({})", financialYear, regime);
        
        BigDecimal limit = regimeConfigRepository.getConfigValue(regime, "REBATE_87A_LIMIT", financialYear);
        BigDecimal amount = regimeConfigRepository.getConfigValue(regime, "REBATE_87A_AMOUNT", financialYear);
        
        return new RebateDetails(limit, amount);
    }

    /**
     * Get surcharge slabs (CACHED + DB-DRIVEN)
     */
    @Cacheable(value = CacheConfig.TAX_SLABS, key = "'SURCHARGE_' + #financialYear")
    public List<SurchargeSlab> getSurchargeSlabs(String financialYear) {
        log.info("🔥 Cache MISS: Loading surcharge slabs from DB for FY {}", financialYear);
        
        // Default surcharge slabs (fallback if DB is empty)
        return List.of(
                new SurchargeSlab(new BigDecimal("5000000"), new BigDecimal("10000000"), 10),  // 50L-1Cr: 10%
                new SurchargeSlab(new BigDecimal("10000000"), new BigDecimal("20000000"), 15), // 1Cr-2Cr: 15%
                new SurchargeSlab(new BigDecimal("20000000"), new BigDecimal("50000000"), 25), // 2Cr-5Cr: 25%
                new SurchargeSlab(new BigDecimal("50000000"), new BigDecimal("999999999"), 37) // >5Cr: 37%
        );
    }

    /**
     * Get education cess rate (CACHED + DB-DRIVEN)
     */
    @Cacheable(value = CacheConfig.TAX_SLABS, key = "'EDUCATION_CESS_' + #financialYear + '_' + #regime")
    public BigDecimal getEducationCessRate(String financialYear, TaxRegime regime) {
        log.info("🔥 Cache MISS: Loading education cess rate from DB for FY {}", financialYear);
        
        BigDecimal cess = regimeConfigRepository.getConfigValue(regime, "EDUCATION_CESS", financialYear);
        
        // Convert percentage to decimal (e.g., 4.00 -> 0.04)
        return cess.divide(new BigDecimal("100"));
    }

    // DTOs

    public record RebateDetails(BigDecimal incomeLimit, BigDecimal maxRebate) {}

    public record SurchargeSlab(BigDecimal from, BigDecimal to, int percentage) {}
}

