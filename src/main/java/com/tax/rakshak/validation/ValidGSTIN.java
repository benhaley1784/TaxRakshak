package com.tax.rakshak.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

/**
 * Validation annotation for Indian GSTIN (Goods and Services Tax Identification Number)
 * Valid format: 99AAAAA9999A9Z9
 * - First 2 digits: State code (01-37)
 * - Next 10 characters: PAN of the entity
 * - 13th character: Entity number (1-9, A-Z)
 * - 14th character: Z (default)
 * - 15th character: Check digit
 * 
 * Example: 29ABCDE1234F1Z5
 */
@Documented
@Constraint(validatedBy = GSTINValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidGSTIN {
    
    String message() default "Invalid GSTIN number. Format should be: 99AAAAA9999A9Z9";
    
    Class<?>[] groups() default {};
    
    Class<? extends Payload>[] payload() default {};
    
    /**
     * Allow null values (default: false)
     */
    boolean allowNull() default false;
}

