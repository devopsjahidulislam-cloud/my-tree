package com.mytree.auth.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Annotation to inject the current authenticated user into controller methods.
 * 
 * Usage:
 * <pre>
 * @GetMapping("/api/me")
 * public ResponseEntity<?> getProfile(@CurrentUser UserEntity user) {
 *     // user is automatically resolved from Security context
 * }
 * </pre>
 * 
 * Throws UnauthorizedException if no authenticated user is present and required=true.
 */
@Target(ElementType.PARAMETER)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface CurrentUser {
    
    /**
     * Whether the user is required (default: true)
     * If false and no user is present, null will be injected
     */
    boolean required() default true;
}
