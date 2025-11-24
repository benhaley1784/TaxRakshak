package com.tax.rakshak.taxrules;

import com.tax.rakshak.regime.TaxRegime;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for TaxSlab entity
 */
@Repository
public interface TaxSlabRepository extends JpaRepository<TaxSlab, Long> {

    /**
     * Find tax slabs by regime and financial year, ordered by slab order
     */
    @Query("SELECT t FROM TaxSlab t WHERE t.regime = :regime AND t.financialYear = :financialYear AND t.active = true ORDER BY t.slabOrder")
    List<TaxSlab> findByRegimeAndFinancialYearAndActiveTrue(
            @Param("regime") TaxRegime regime,
            @Param("financialYear") String financialYear
    );

    /**
     * Find all active tax slabs for a financial year
     */
    @Query("SELECT t FROM TaxSlab t WHERE t.financialYear = :financialYear AND t.active = true ORDER BY t.regime, t.slabOrder")
    List<TaxSlab> findByFinancialYearAndActiveTrue(@Param("financialYear") String financialYear);

    /**
     * Check if tax slabs exist for a given regime and financial year
     */
    boolean existsByRegimeAndFinancialYearAndActiveTrue(TaxRegime regime, String financialYear);
}

