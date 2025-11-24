package com.tax.rakshak.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

/**
 * Validation annotation for Indian mobile phone numbers
 * Valid format: 10 digits starting with 6, 7, 8, or 9
 * Examples: 9876543210, 8123456789, 7012345678, 6234567890
 */
@Documented
@Constraint(validatedBy = PhoneIndianValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidPhoneIndian {
    
    String message() default "Invalid Indian mobile number. Must be 10 digits starting with 6, 7, 8, or 9";
    
    Class<?>[] groups() default {};
    
    Class<? extends Payload>[] payload() default {};
    
    /**
     * Allow null values (default: false)
     */
    boolean allowNull() default false;
}

