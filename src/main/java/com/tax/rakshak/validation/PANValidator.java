package com.tax.rakshak.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.Set;
import java.util.regex.Pattern;

/**
 * Validator for Indian PAN (Permanent Account Number)
 * Format: AAAAA9999A
 */
public class PANValidator implements ConstraintValidator<ValidPAN, String> {

    // PAN pattern: 5 uppercase letters, 4 digits, 1 uppercase letter
    private static final Pattern PAN_PATTERN = Pattern.compile("^[A-Z]{5}[0-9]{4}[A-Z]$");
    
    // Valid entity types for 4th character
    private static final Set<Character> VALID_ENTITY_TYPES = Set.of(
            'P',  // Person/Individual
            'F',  // Firm/Partnership
            'C',  // Company
            'H',  // Hindu Undivided Family (HUF)
            'A',  // Association of Persons (AOP)
            'T',  // Trust
            'B',  // Body of Individuals (BOI)
            'L',  // Local Authority
            'J',  // Artificial Juridical Person
            'G',  // Government
            'K'   // Krish (Farmer/Agricultural)
    );
    
    private boolean allowNull;
    private boolean validateEntityType;

    @Override
    public void initialize(ValidPAN constraintAnnotation) {
        this.allowNull = constraintAnnotation.allowNull();
        this.validateEntityType = constraintAnnotation.validateEntityType();
    }

    @Override
    public boolean isValid(String pan, ConstraintValidatorContext context) {
        // Handle null or empty values
        if (pan == null || pan.trim().isEmpty()) {
            return allowNull;
        }
        
        // Remove whitespace and convert to uppercase
        String cleanedPAN = pan.replaceAll("\\s", "").toUpperCase();
        
        // Check basic pattern
        if (!PAN_PATTERN.matcher(cleanedPAN).matches()) {
            return false;
        }
        
        // Validate entity type (4th character) if required
        if (validateEntityType) {
            char entityType = cleanedPAN.charAt(3);
            if (!VALID_ENTITY_TYPES.contains(entityType)) {
                context.disableDefaultConstraintViolation();
                context.buildConstraintViolationWithTemplate(
                        "Invalid PAN: 4th character must be a valid entity type " +
                        "(P-Person, F-Firm, C-Company, H-HUF, A-AOP, T-Trust, etc.)"
                ).addConstraintViolation();
                return false;
            }
        }
        
        // Additional check: 5th character should be a letter (first letter of name)
        char fifthChar = cleanedPAN.charAt(4);
        if (!Character.isLetter(fifthChar)) {
            return false;
        }
        
        return true;
    }
}

