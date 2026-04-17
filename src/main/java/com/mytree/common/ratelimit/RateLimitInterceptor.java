package com.mytree.common.ratelimit;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mytree.common.api.ApiError;
import com.mytree.common.api.ApiResponse;
import com.mytree.common.logging.RequestContext;
import com.mytree.users.entity.UserEntity;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.lang.NonNull;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;
import java.util.Map;

/**
 * Rate Limit Interceptor
 * 
 * Intercepts requests and enforces rate limiting based on @RateLimit annotation.
 * 
 * Returns 429 Too Many Requests with proper headers when limit is exceeded:
 * - X-RateLimit-Limit: Maximum requests allowed
 * - X-RateLimit-Remaining: Remaining requests in current window
 * - X-RateLimit-Reset: Seconds until the rate limit resets
 * - Retry-After: Seconds to wait before retrying
 * 
 * @author MyTree Team
 * @since 1.0.0
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RateLimitInterceptor implements HandlerInterceptor {

    private final RateLimitService rateLimitService;
    private final ObjectMapper objectMapper;

    private static final String HEADER_LIMIT = "X-RateLimit-Limit";
    private static final String HEADER_REMAINING = "X-RateLimit-Remaining";
    private static final String HEADER_RESET = "X-RateLimit-Reset";
    private static final String HEADER_RETRY_AFTER = "Retry-After";

    @Override
    public boolean preHandle(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull Object handler
    ) throws IOException {
        
        if (!rateLimitService.isEnabled()) {
            return true;
        }

        // Only apply to controller methods
        if (!(handler instanceof HandlerMethod handlerMethod)) {
            return true;
        }

        // Check for @RateLimit annotation
        RateLimit rateLimit = handlerMethod.getMethodAnnotation(RateLimit.class);
        if (rateLimit == null) {
            rateLimit = handlerMethod.getBeanType().getAnnotation(RateLimit.class);
        }
        
        if (rateLimit == null) {
            // No rate limit annotation - use default global limit
            return applyDefaultRateLimit(request, response);
        }

        // Build rate limit key
        String key = buildKey(request, rateLimit);
        
        // Check rate limit
        RateLimitService.RateLimitResult result = rateLimitService.tryConsume(
                key,
                rateLimit.requests(),
                rateLimit.durationSeconds()
        );

        // Set rate limit headers
        response.setHeader(HEADER_LIMIT, String.valueOf(rateLimit.requests()));
        response.setHeader(HEADER_REMAINING, String.valueOf(result.remaining()));

        if (!result.allowed()) {
            return handleRateLimitExceeded(response, result, rateLimit.requests());
        }

        return true;
    }

    /**
     * Apply default global rate limit for endpoints without @RateLimit annotation
     */
    private boolean applyDefaultRateLimit(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String key = RateLimitService.ipKey(RequestContext.getClientIp(), request.getRequestURI());
        RateLimitService.RateLimitResult result = rateLimitService.tryConsume(key);
        
        if (!result.allowed()) {
            return handleRateLimitExceeded(response, result, 100);
        }
        
        return true;
    }

    /**
     * Build the rate limit key based on configuration
     */
    private String buildKey(HttpServletRequest request, RateLimit rateLimit) {
        String endpoint = request.getMethod() + ":" + request.getRequestURI();
        
        if (!rateLimit.keySuffix().isEmpty()) {
            endpoint = endpoint + ":" + rateLimit.keySuffix();
        }

        String ip = RequestContext.getClientIp();
        String userId = getCurrentUserId();

        return switch (rateLimit.keyType()) {
            case IP -> RateLimitService.ipKey(ip, endpoint);
            case USER -> userId != null 
                    ? RateLimitService.userKey(userId, endpoint) 
                    : RateLimitService.ipKey(ip, endpoint);
            case IP_AND_USER -> userId != null 
                    ? RateLimitService.combinedKey(ip, userId, endpoint) 
                    : RateLimitService.ipKey(ip, endpoint);
        };
    }

    /**
     * Get current authenticated user ID
     */
    private String getCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof UserEntity user) {
            return user.getId().toString();
        }
        return null;
    }

    /**
     * Handle rate limit exceeded response
     */
    private boolean handleRateLimitExceeded(
            HttpServletResponse response,
            RateLimitService.RateLimitResult result,
            int limit
    ) throws IOException {
        response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setHeader(HEADER_LIMIT, String.valueOf(limit));
        response.setHeader(HEADER_REMAINING, "0");
        response.setHeader(HEADER_RESET, String.valueOf(result.retryAfterSeconds()));
        response.setHeader(HEADER_RETRY_AFTER, String.valueOf(result.retryAfterSeconds()));

        ApiResponse<Void> errorResponse = ApiResponse.error(
                ApiError.of(
                        "RATE_LIMIT_EXCEEDED",
                        "Too many requests. Please try again later.",
                        Map.of(
                                "retryAfterSeconds", result.retryAfterSeconds(),
                                "limit", limit
                        )
                )
        );

        response.getWriter().write(objectMapper.writeValueAsString(errorResponse));
        return false;
    }
}
