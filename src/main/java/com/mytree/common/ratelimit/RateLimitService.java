package com.mytree.common.ratelimit;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Refill;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

/**
 * Rate Limiting Service
 * 
 * Provides distributed rate limiting using Bucket4j algorithm (Token Bucket).
 * Uses Caffeine cache for in-memory storage. For production with multiple
 * instances, replace with Redis-backed storage.
 * 
 * Features:
 * - Per-IP rate limiting
 * - Per-user rate limiting
 * - Customizable limits per endpoint
 * - Automatic bucket cleanup
 * 
 * @author MyTree Team
 * @since 1.0.0
 */
@Slf4j
@Service
public class RateLimitService {

    private final Cache<String, Bucket> bucketCache;
    private final boolean enabled;

    // Default rate limits
    @Value("${mytree.ratelimit.default-requests:100}")
    private int defaultRequests;

    @Value("${mytree.ratelimit.default-duration-seconds:60}")
    private int defaultDurationSeconds;

    public RateLimitService(
            @Value("${mytree.ratelimit.enabled:true}") boolean enabled,
            @Value("${mytree.ratelimit.cache-size:10000}") int cacheSize,
            @Value("${mytree.ratelimit.cache-expire-minutes:10}") int cacheExpireMinutes
    ) {
        this.enabled = enabled;
        
        // Initialize Caffeine cache for bucket storage
        this.bucketCache = Caffeine.newBuilder()
                .maximumSize(cacheSize)
                .expireAfterAccess(cacheExpireMinutes, TimeUnit.MINUTES)
                .build();
        
        log.info("🚦 Rate limiting initialized: enabled={}, cacheSize={}", enabled, cacheSize);
    }

    /**
     * Check if a request is allowed under rate limiting
     * 
     * @param key Unique key for the rate limit bucket (e.g., IP, userId, endpoint)
     * @param requests Maximum requests allowed
     * @param durationSeconds Time window in seconds
     * @return RateLimitResult with allowed status and remaining tokens
     */
    public RateLimitResult tryConsume(String key, int requests, int durationSeconds) {
        if (!enabled) {
            return RateLimitResult.allowed(requests);
        }

        Bucket bucket = bucketCache.get(key, k -> createBucket(requests, durationSeconds));
        
        if (bucket.tryConsume(1)) {
            long remaining = bucket.getAvailableTokens();
            return RateLimitResult.allowed(remaining);
        }
        
        // Calculate retry after time
        long waitTimeNanos = bucket.estimateAbilityToConsume(1).getNanosToWaitForRefill();
        long retryAfterSeconds = Duration.ofNanos(waitTimeNanos).toSeconds() + 1;
        
        log.warn("🚫 Rate limit exceeded for key: {} (limit: {}/{}s)", key, requests, durationSeconds);
        
        return RateLimitResult.exceeded(retryAfterSeconds);
    }

    /**
     * Check with default rate limits
     */
    public RateLimitResult tryConsume(String key) {
        return tryConsume(key, defaultRequests, defaultDurationSeconds);
    }

    /**
     * Create a new bucket with specified limits
     */
    private Bucket createBucket(int requests, int durationSeconds) {
        Bandwidth limit = Bandwidth.classic(
                requests,
                Refill.intervally(requests, Duration.ofSeconds(durationSeconds))
        );
        
        return Bucket.builder()
                .addLimit(limit)
                .build();
    }

    /**
     * Generate rate limit key for IP-based limiting
     */
    public static String ipKey(String ip, String endpoint) {
        return "ip:" + ip + ":" + endpoint;
    }

    /**
     * Generate rate limit key for user-based limiting
     */
    public static String userKey(String userId, String endpoint) {
        return "user:" + userId + ":" + endpoint;
    }

    /**
     * Generate rate limit key for combined IP + User limiting
     */
    public static String combinedKey(String ip, String userId, String endpoint) {
        return "combined:" + ip + ":" + userId + ":" + endpoint;
    }

    /**
     * Check if rate limiting is enabled
     */
    public boolean isEnabled() {
        return enabled;
    }

    /**
     * Clear all rate limit buckets (for testing)
     */
    public void clearAll() {
        bucketCache.invalidateAll();
    }

    /**
     * Rate limit check result
     */
    public record RateLimitResult(
            boolean allowed,
            long remaining,
            long retryAfterSeconds
    ) {
        public static RateLimitResult allowed(long remaining) {
            return new RateLimitResult(true, remaining, 0);
        }

        public static RateLimitResult exceeded(long retryAfterSeconds) {
            return new RateLimitResult(false, 0, retryAfterSeconds);
        }
    }
}
