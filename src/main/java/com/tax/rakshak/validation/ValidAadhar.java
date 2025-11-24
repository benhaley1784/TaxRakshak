package com.tax.rakshak.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

/**
 * Validation annotation for Indian Aadhaar number
 * Valid format: 12 digits
 * - Cannot start with 0 or 1
 * - Uses Verhoeff algorithm for checksum validation
 * 
 * Examples: 234567890123, 987654321098
 */
@Documented
@Constraint(validatedBy = AadharValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidAadhar {
    
    String message() default "Invalid Aadhaar number. Must be 12 digits and pass checksum validation";
    
    Class<?>[] groups() default {};
    
    Class<? extends Payload>[] payload() default {};
    
    /**
     * Allow null values (default: false)
     */
    boolean allowNull() default false;
    
    /**
     * Validate checksum using Verhoeff algorithm (default: true)
     */
    boolean validateChecksum() default true;
}

