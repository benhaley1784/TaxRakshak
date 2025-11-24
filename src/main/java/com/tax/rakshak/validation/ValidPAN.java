package com.tax.rakshak.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

/**
 * Validation annotation for Indian PAN (Permanent Account Number)
 * Valid format: AAAAA9999A
 * - First 3 characters: Alphabetic series (AAA to ZZZ)
 * - 4th character: Status (P-Person, F-Firm, C-Company, H-HUF, A-AOP, T-Trust, etc.)
 * - 5th character: First character of surname/name
 * - Next 4 characters: Sequential number (0001 to 9999)
 * - Last character: Check digit (alphabetic)
 * 
 * Examples: ABCDE1234F, BNZAA2318J, AFZPK7190K
 */
@Documented
@Constraint(validatedBy = PANValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidPAN {
    
    String message() default "Invalid PAN number. Format should be: AAAAA9999A (e.g., ABCDE1234F)";
    
    Class<?>[] groups() default {};
    
    Class<? extends Payload>[] payload() default {};
    
    /**
     * Allow null values (default: false)
     */
    boolean allowNull() default false;
    
    /**
     * Validate entity type (4th character)
     * When true, checks if 4th character is valid entity type
     */
    boolean validateEntityType() default true;
}

