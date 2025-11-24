package com.tax.rakshak.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.regex.Pattern;

/**
 * Validator for Indian GSTIN (Goods and Services Tax Identification Number)
 * Format: 99AAAAA9999A9Z9
 */
public class GSTINValidator implements ConstraintValidator<ValidGSTIN, String> {

    // GSTIN pattern: 2 digits (state), 10 chars (PAN), 1 char (entity), Z, 1 char (check digit)
    private static final Pattern GSTIN_PATTERN = Pattern.compile(
            "^[0-9]{2}[A-Z]{5}[0-9]{4}[A-Z][1-9A-Z]Z[0-9A-Z]$"
    );
    
    // Valid state codes (01-37, excluding some)
    private static final Pattern STATE_CODE_PATTERN = Pattern.compile(
            "^(0[1-9]|[12][0-9]|3[0-7]).*$"
    );
    
    private boolean allowNull;

    @Override
    public void initialize(ValidGSTIN constraintAnnotation) {
        this.allowNull = constraintAnnotation.allowNull();
    }

    @Override
    public boolean isValid(String gstin, ConstraintValidatorContext context) {
        // Handle null or empty values
        if (gstin == null || gstin.trim().isEmpty()) {
            return allowNull;
        }
        
        // Remove whitespace and convert to uppercase
        String cleaned = gstin.replaceAll("\\s", "").toUpperCase();
        
        // Check if length is exactly 15
        if (cleaned.length() != 15) {
            return false;
        }
        
        // Check basic pattern
        if (!GSTIN_PATTERN.matcher(cleaned).matches()) {
            return false;
        }
        
        // Validate state code
        if (!STATE_CODE_PATTERN.matcher(cleaned).matches()) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate(
                    "Invalid GSTIN: State code must be between 01 and 37"
            ).addConstraintViolation();
            return false;
        }
        
        // Validate PAN portion (characters 3-12)
        String panPortion = cleaned.substring(2, 12);
        if (!Pattern.compile("^[A-Z]{5}[0-9]{4}[A-Z]$").matcher(panPortion).matches()) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate(
                    "Invalid GSTIN: PAN portion (characters 3-12) is invalid"
            ).addConstraintViolation();
            return false;
        }
        
        // Validate 14th character is 'Z'
        if (cleaned.charAt(13) != 'Z') {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate(
                    "Invalid GSTIN: 14th character must be 'Z'"
            ).addConstraintViolation();
            return false;
        }
        
        return true;
    }
}

