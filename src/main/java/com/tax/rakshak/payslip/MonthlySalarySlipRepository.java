package com.tax.rakshak.payslip;

import com.tax.rakshak.document.Document;
import com.tax.rakshak.user.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for MonthlySalarySlip entity
 */
@Repository
public interface MonthlySalarySlipRepository extends JpaRepository<MonthlySalarySlip, Long> {

    /**
     * Find salary slip by document
     */
    List<MonthlySalarySlip> findByDocument(Document document);

    /**
     * Find salary slip by document ID
     */
    List<MonthlySalarySlip> findByDocumentId(Long documentId);

    /**
     * Find all salary slips for a user
     */
    List<MonthlySalarySlip> findByUserOrderByYearDescMonthDesc(User user);

    /**
     * Find salary slip by user, month, and year
     */
    Optional<MonthlySalarySlip> findByUserAndMonthAndYear(User user, Integer month, Integer year);

    /**
     * Find salary slips by user and year
     */
    List<MonthlySalarySlip> findByUserAndYearOrderByMonthDesc(User user, Integer year);

    /**
     * Find salary slips by user and parsing status
     */
    List<MonthlySalarySlip> findByUserAndParsingStatus(User user, String parsingStatus);

    /**
     * Find salary slips by company template
     */
    List<MonthlySalarySlip> findByCompanyTemplate(PayslipTemplate template);

    /**
     * Get total gross earnings for user in a year
     */
    @Query("SELECT SUM(s.grossEarnings) FROM MonthlySalarySlip s WHERE s.user = :user AND s.year = :year AND s.parsingStatus = 'SUCCESS'")
    Double getTotalGrossEarningsForYear(@Param("user") User user, @Param("year") Integer year);

    /**
     * Get total TDS for user in a year
     */
    @Query("SELECT SUM(s.tds) FROM MonthlySalarySlip s WHERE s.user = :user AND s.year = :year AND s.parsingStatus = 'SUCCESS'")
    Double getTotalTdsForYear(@Param("user") User user, @Param("year") Integer year);

    /**
     * Get total net pay for user in a year
     */
    @Query("SELECT SUM(s.netPay) FROM MonthlySalarySlip s WHERE s.user = :user AND s.year = :year AND s.parsingStatus = 'SUCCESS'")
    Double getTotalNetPayForYear(@Param("user") User user, @Param("year") Integer year);

    /**
     * Count salary slips by parsing status
     */
    long countByParsingStatus(String parsingStatus);

    /**
     * Check if salary slip exists for user in month/year
     */
    boolean existsByUserAndMonthAndYear(User user, Integer month, Integer year);

    /**
     * Get months with salary slips for user and year
     */
    @Query("SELECT DISTINCT s.month FROM MonthlySalarySlip s WHERE s.user = :user AND s.year = :year ORDER BY s.month")
    List<Integer> getMonthsWithSalarySlips(@Param("user") User user, @Param("year") Integer year);
}

