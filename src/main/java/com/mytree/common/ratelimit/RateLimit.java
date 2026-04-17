package com.mytree.common.ratelimit;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Rate Limit Annotation
 * 
 * Apply to controller methods to enable rate limiting.
 * 
 * Usage:
 * <pre>
 * {@code
 * @RateLimit(requests = 10, duration = 60, unit = TimeUnit.SECONDS)
 * @PostMapping("/send-otp")
 * public ResponseEntity<Void> sendOtp(...) { ... }
 * }
 * </pre>
 * 
 * @author MyTree Team
 * @since 1.0.0
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface RateLimit {

    /**
     * Maximum number of requests allowed within the duration
     */
    int requests() default 60;

    /**
     * Duration in seconds for the rate limit window
     */
    int durationSeconds() default 60;

    /**
     * Key type for rate limiting
     * - IP: Rate limit by client IP address
     * - USER: Rate limit by authenticated user ID
     * - IP_AND_USER: Rate limit by both IP and user
     */
    KeyType keyType() default KeyType.IP;

    /**
     * Optional custom key suffix for different limits on same endpoint
     */
    String keySuffix() default "";

    enum KeyType {
        IP,
        USER,
        IP_AND_USER
    }
}
