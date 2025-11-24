package com.tax.rakshak.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.regex.Pattern;

/**
 * Validator for Indian mobile phone numbers
 * Validates 10-digit numbers starting with 6, 7, 8, or 9
 */
public class PhoneIndianValidator implements ConstraintValidator<ValidPhoneIndian, String> {

    // Indian mobile number pattern: starts with 6-9, followed by 9 digits
    private static final Pattern INDIAN_MOBILE_PATTERN = Pattern.compile("^[6-9][0-9]{9}$");
    
    private boolean allowNull;

    @Override
    public void initialize(ValidPhoneIndian constraintAnnotation) {
        this.allowNull = constraintAnnotation.allowNull();
    }

    @Override
    public boolean isValid(String phoneNumber, ConstraintValidatorContext context) {
        // Handle null values
        if (phoneNumber == null || phoneNumber.trim().isEmpty()) {
            return allowNull;
        }
        
        // Remove all whitespace, dashes, parentheses, and plus signs
        String cleaned = phoneNumber.replaceAll("[\\s\\-()\\+]", "");
        
        // Remove country code if present (91 for India)
        if (cleaned.startsWith("91") && cleaned.length() == 12) {
            cleaned = cleaned.substring(2);
        }
        
        // Remove leading 0 if present (old format)
        if (cleaned.startsWith("0") && cleaned.length() == 11) {
            cleaned = cleaned.substring(1);
        }
        
        // Validate the cleaned number
        return INDIAN_MOBILE_PATTERN.matcher(cleaned).matches();
    }
}

