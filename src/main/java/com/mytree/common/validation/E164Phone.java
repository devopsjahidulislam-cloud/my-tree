package com.mytree.common.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Validates phone numbers in E.164 format.
 * 
 * E.164 format: +[country code][subscriber number]
 * Example: +8801712345678 (Bangladesh), +14155551234 (US)
 * 
 * - Must start with +
 * - Country code: 1-3 digits
 * - Total length: 8-15 digits (including country code)
 */
@Documented
@Constraint(validatedBy = E164PhoneValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface E164Phone {
    
    String message() default "Phone number must be in E.164 format (e.g., +8801712345678)";
    
    Class<?>[] groups() default {};
    
    Class<? extends Payload>[] payload() default {};
    
    /**
     * Allow null values (default: true)
     */
    boolean nullable() default true;
}
