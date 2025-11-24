package com.tax.rakshak.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.regex.Pattern;

/**
 * Validator for Indian Aadhaar number
 * Validates 12-digit number with Verhoeff algorithm checksum
 */
public class AadharValidator implements ConstraintValidator<ValidAadhar, String> {

    private static final Pattern AADHAR_PATTERN = Pattern.compile("^[2-9][0-9]{11}$");
    
    // Verhoeff algorithm tables
    private static final int[][] MULTIPLICATION_TABLE = {
        {0, 1, 2, 3, 4, 5, 6, 7, 8, 9},
        {1, 2, 3, 4, 0, 6, 7, 8, 9, 5},
        {2, 3, 4, 0, 1, 7, 8, 9, 5, 6},
        {3, 4, 0, 1, 2, 8, 9, 5, 6, 7},
        {4, 0, 1, 2, 3, 9, 5, 6, 7, 8},
        {5, 9, 8, 7, 6, 0, 4, 3, 2, 1},
        {6, 5, 9, 8, 7, 1, 0, 4, 3, 2},
        {7, 6, 5, 9, 8, 2, 1, 0, 4, 3},
        {8, 7, 6, 5, 9, 3, 2, 1, 0, 4},
        {9, 8, 7, 6, 5, 4, 3, 2, 1, 0}
    };

    private static final int[][] PERMUTATION_TABLE = {
        {0, 1, 2, 3, 4, 5, 6, 7, 8, 9},
        {1, 5, 7, 6, 2, 8, 3, 0, 9, 4},
        {5, 8, 0, 3, 7, 9, 6, 1, 4, 2},
        {8, 9, 1, 6, 0, 4, 3, 5, 2, 7},
        {9, 4, 5, 3, 1, 2, 6, 8, 7, 0},
        {4, 2, 8, 6, 5, 7, 3, 9, 0, 1},
        {2, 7, 9, 3, 8, 0, 6, 4, 1, 5},
        {7, 0, 4, 6, 9, 1, 3, 2, 5, 8}
    };

    private boolean allowNull;
    private boolean validateChecksum;

    @Override
    public void initialize(ValidAadhar constraintAnnotation) {
        this.allowNull = constraintAnnotation.allowNull();
        this.validateChecksum = constraintAnnotation.validateChecksum();
    }

    @Override
    public boolean isValid(String aadhar, ConstraintValidatorContext context) {
        // Handle null or empty values
        if (aadhar == null || aadhar.trim().isEmpty()) {
            return allowNull;
        }
        
        // Remove all whitespace and dashes
        String cleaned = aadhar.replaceAll("[\\s\\-]", "");
        
        // Check basic pattern (12 digits, cannot start with 0 or 1)
        if (!AADHAR_PATTERN.matcher(cleaned).matches()) {
            return false;
        }
        
        // Validate checksum if required
        if (validateChecksum) {
            return verifyVerhoeffChecksum(cleaned);
        }
        
        return true;
    }

    /**
     * Verify Aadhaar number using Verhoeff algorithm
     */
    private boolean verifyVerhoeffChecksum(String aadhar) {
        int checksum = 0;
        for (int i = 0; i < aadhar.length(); i++) {
            int digit = Character.getNumericValue(aadhar.charAt(aadhar.length() - i - 1));
            checksum = MULTIPLICATION_TABLE[checksum][PERMUTATION_TABLE[i % 8][digit]];
        }
        return checksum == 0;
    }
}

