package com.mytree.common.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.regex.Pattern;

/**
 * Validator implementation for E.164 phone number format.
 * 
 * E.164 specification:
 * - Starts with + (plus sign)
 * - Followed by country code (1-3 digits)
 * - Then subscriber number
 * - Total digit length: 8-15 (most common range)
 * 
 * Examples:
 * - +8801712345678 (Bangladesh)
 * - +14155551234 (USA)
 * - +447911123456 (UK)
 */
public class E164PhoneValidator implements ConstraintValidator<E164Phone, String> {

    /**
     * E.164 pattern: + followed by 8-15 digits
     * - ^ start of string
     * - \+ literal plus sign
     * - [1-9] first digit cannot be 0
     * - \d{7,14} 7-14 more digits (total 8-15 digits)
     * - $ end of string
     */
    private static final Pattern E164_PATTERN = Pattern.compile("^\\+[1-9]\\d{7,14}$");

    private boolean nullable;

    @Override
    public void initialize(E164Phone constraintAnnotation) {
        this.nullable = constraintAnnotation.nullable();
    }

    @Override
    public boolean isValid(String phoneNumber, ConstraintValidatorContext context) {
        // Null check
        if (phoneNumber == null) {
            return nullable;
        }

        // Empty check
        if (phoneNumber.isBlank()) {
            return nullable;
        }

        // Validate E.164 format
        return E164_PATTERN.matcher(phoneNumber).matches();
    }

    /**
     * Static utility method for validating E.164 format
     */
    public static boolean isValidE164(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.isBlank()) {
            return false;
        }
        return E164_PATTERN.matcher(phoneNumber).matches();
    }

    /**
     * Format phone number to E.164 if possible
     * Strips spaces, dashes, parentheses
     * Adds + if missing
     */
    public static String normalizeToE164(String phoneNumber) {
        if (phoneNumber == null) {
            return null;
        }

        // Remove all non-digit characters except leading +
        String normalized = phoneNumber.replaceAll("[^\\d+]", "");

        // Add + if missing and starts with country code
        if (!normalized.startsWith("+") && normalized.length() >= 8) {
            normalized = "+" + normalized;
        }

        return normalized;
    }
}
