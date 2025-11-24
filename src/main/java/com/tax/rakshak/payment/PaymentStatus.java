package com.tax.rakshak.payment;

/**
 * Payment status enum
 */
public enum PaymentStatus {
    CREATED,        // Payment order created
    PENDING,        // Payment initiated by user
    AUTHORIZED,     // Payment authorized (needs capture)
    CAPTURED,       // Payment successful
    FAILED,         // Payment failed
    REFUNDED,       // Payment refunded
    CANCELLED       // Payment cancelled
}

