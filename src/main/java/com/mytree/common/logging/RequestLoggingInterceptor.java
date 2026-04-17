package com.mytree.common.logging;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.util.Arrays;
import java.util.List;

/**
 * Request/Response Logging Interceptor
 * 
 * Logs incoming requests and outgoing responses with timing information.
 * 
 * Features:
 * - Configurable log level
 * - Sensitive header filtering
 * - Body logging (optional, configurable)
 * - Slow request detection
 * - Excludes health check endpoints
 * 
 * @author MyTree Team
 * @since 1.0.0
 */
@Slf4j
@Component
public class RequestLoggingInterceptor implements HandlerInterceptor {

    private static final String START_TIME_ATTR = "requestStartTime";
    
    /**
     * Headers that should never be logged
     */
    private static final List<String> SENSITIVE_HEADERS = Arrays.asList(
            "authorization",
            "cookie",
            "set-cookie",
            "x-api-key",
            "api-key",
            "password"
    );

    /**
     * Endpoints to exclude from logging
     */
    private static final List<String> EXCLUDED_PATHS = Arrays.asList(
            "/health",
            "/actuator",
            "/favicon.ico",
            "/swagger-ui",
            "/api-docs"
    );

    @Value("${mytree.logging.slow-request-threshold-ms:1000}")
    private long slowRequestThresholdMs;

    @Value("${mytree.logging.log-request-body:false}")
    private boolean logRequestBody;

    @Value("${mytree.logging.log-response-body:false}")
    private boolean logResponseBody;

    @Override
    public boolean preHandle(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull Object handler
    ) {
        if (shouldSkip(request)) {
            return true;
        }

        request.setAttribute(START_TIME_ATTR, System.currentTimeMillis());

        // Log request
        log.info("▶ {} {} | IP: {} | UA: {}",
                request.getMethod(),
                getFullUrl(request),
                RequestContext.getClientIp(),
                truncate(request.getHeader("User-Agent"), 50)
        );

        // Log request body if enabled and applicable
        if (logRequestBody && isBodyRequest(request)) {
            logRequestBody(request);
        }

        return true;
    }

    @Override
    public void afterCompletion(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull Object handler,
            Exception ex
    ) {
        if (shouldSkip(request)) {
            return;
        }

        Long startTime = (Long) request.getAttribute(START_TIME_ATTR);
        long duration = startTime != null ? System.currentTimeMillis() - startTime : 0;

        int status = response.getStatus();
        String statusEmoji = getStatusEmoji(status);

        // Log response
        log.info("{} {} {} | {} | {}ms{}",
                statusEmoji,
                request.getMethod(),
                request.getRequestURI(),
                status,
                duration,
                duration > slowRequestThresholdMs ? " ⚠️ SLOW" : ""
        );

        // Log exception if present
        if (ex != null) {
            log.error("❌ Request failed with exception: {}", ex.getMessage());
        }

        // Log slow request warning
        if (duration > slowRequestThresholdMs) {
            log.warn("🐢 Slow request detected: {} {} took {}ms (threshold: {}ms)",
                    request.getMethod(),
                    request.getRequestURI(),
                    duration,
                    slowRequestThresholdMs
            );
        }

        // Log response body if enabled
        if (logResponseBody && response instanceof ContentCachingResponseWrapper wrapper) {
            logResponseBody(wrapper);
        }
    }

    /**
     * Check if this request should be skipped from logging
     */
    private boolean shouldSkip(HttpServletRequest request) {
        String uri = request.getRequestURI();
        return EXCLUDED_PATHS.stream().anyMatch(uri::startsWith);
    }

    /**
     * Get full URL including query string
     */
    private String getFullUrl(HttpServletRequest request) {
        StringBuilder url = new StringBuilder(request.getRequestURI());
        String queryString = request.getQueryString();
        if (queryString != null) {
            url.append("?").append(queryString);
        }
        return url.toString();
    }

    /**
     * Check if request might have a body
     */
    private boolean isBodyRequest(HttpServletRequest request) {
        String method = request.getMethod();
        return "POST".equals(method) || "PUT".equals(method) || "PATCH".equals(method);
    }

    /**
     * Log request body (if wrapped)
     */
    private void logRequestBody(HttpServletRequest request) {
        if (request instanceof ContentCachingRequestWrapper wrapper) {
            byte[] content = wrapper.getContentAsByteArray();
            if (content.length > 0) {
                String body = new String(content).replaceAll("\\s+", " ");
                log.debug("📥 Request Body: {}", truncate(body, 500));
            }
        }
    }

    /**
     * Log response body (if wrapped)
     */
    private void logResponseBody(ContentCachingResponseWrapper wrapper) {
        byte[] content = wrapper.getContentAsByteArray();
        if (content.length > 0) {
            String body = new String(content).replaceAll("\\s+", " ");
            log.debug("📤 Response Body: {}", truncate(body, 500));
        }
    }

    /**
     * Get emoji for HTTP status code
     */
    private String getStatusEmoji(int status) {
        if (status >= 200 && status < 300) return "✅";
        if (status >= 300 && status < 400) return "↪️";
        if (status >= 400 && status < 500) return "⚠️";
        if (status >= 500) return "❌";
        return "❓";
    }

    /**
     * Truncate string to max length
     */
    private String truncate(String value, int maxLength) {
        if (value == null) return "unknown";
        return value.length() <= maxLength ? value : value.substring(0, maxLength) + "...";
    }
}
