package com.tax.rakshak.payment;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository for Payment entity
 */
@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {

    Optional<Payment> findByRazorpayOrderId(String razorpayOrderId);

    Optional<Payment> findByRazorpayPaymentId(String razorpayPaymentId);

    List<Payment> findByUserId(Long userId);

    Page<Payment> findByUserId(Long userId, Pageable pageable);

    List<Payment> findByUserIdAndStatus(Long userId, PaymentStatus status);

    @Query("SELECT p FROM Payment p WHERE p.userId = :userId AND p.status = 'CAPTURED' ORDER BY p.paidAt DESC")
    List<Payment> findSuccessfulPaymentsByUserId(Long userId);

    @Query("SELECT SUM(p.amount) FROM Payment p WHERE p.status = 'CAPTURED' AND p.paidAt >= :startDate AND p.paidAt <= :endDate")
    java.math.BigDecimal sumRevenueByDateRange(LocalDateTime startDate, LocalDateTime endDate);

    @Query("SELECT COUNT(p) FROM Payment p WHERE p.status = 'CAPTURED' AND p.paidAt >= :startDate")
    long countSuccessfulPaymentsSince(LocalDateTime startDate);
}

