package com.tax.rakshak.taxrules;

import com.tax.rakshak.regime.TaxRegime;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Repository for RegimeConfig entity
 */
@Repository
public interface RegimeConfigRepository extends JpaRepository<RegimeConfig, Long> {

    /**
     * Find regime config by regime, config key, and financial year
     */
    @Query("SELECT r FROM RegimeConfig r WHERE r.regime = :regime AND r.configKey = :configKey AND r.financialYear = :financialYear AND r.active = true")
    Optional<RegimeConfig> findByRegimeAndConfigKeyAndFinancialYearAndActiveTrue(
            @Param("regime") TaxRegime regime,
            @Param("configKey") String configKey,
            @Param("financialYear") String financialYear
    );

    /**
     * Find all regime config for a regime and financial year
     */
    @Query("SELECT r FROM RegimeConfig r WHERE r.regime = :regime AND r.financialYear = :financialYear AND r.active = true ORDER BY r.configKey")
    List<RegimeConfig> findByRegimeAndFinancialYearAndActiveTrue(
            @Param("regime") TaxRegime regime,
            @Param("financialYear") String financialYear
    );

    /**
     * Find all regime config for a financial year
     */
    @Query("SELECT r FROM RegimeConfig r WHERE r.financialYear = :financialYear AND r.active = true ORDER BY r.regime, r.configKey")
    List<RegimeConfig> findByFinancialYearAndActiveTrue(@Param("financialYear") String financialYear);

    /**
     * Get config value as BigDecimal
     */
    default BigDecimal getConfigValue(TaxRegime regime, String configKey, String financialYear) {
        return findByRegimeAndConfigKeyAndFinancialYearAndActiveTrue(regime, configKey, financialYear)
                .map(RegimeConfig::getConfigValue)
                .orElse(BigDecimal.ZERO);
    }
}

