package com.mytree.common.logging;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

/**
 * Request Tracing Filter
 * 
 * Assigns a unique correlation ID to each request for distributed tracing.
 * If client sends X-Request-ID header, that is used; otherwise a new UUID is generated.
 * 
 * The correlation ID is:
 * - Added to MDC for structured logging
 * - Added to response header for client correlation
 * - Available via RequestContext for downstream services
 * 
 * @author MyTree Team
 * @since 1.0.0
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class RequestTraceFilter extends OncePerRequestFilter {

    public static final String REQUEST_ID_HEADER = "X-Request-ID";
    public static final String MDC_REQUEST_ID = "requestId";
    public static final String MDC_USER_ID = "userId";
    public static final String MDC_CLIENT_IP = "clientIp";
    public static final String MDC_USER_AGENT = "userAgent";
    public static final String MDC_METHOD = "httpMethod";
    public static final String MDC_URI = "requestUri";

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {
        
        long startTime = System.currentTimeMillis();
        
        try {
            // Generate or use provided request ID
            String requestId = extractOrGenerateRequestId(request);
            
            // Set MDC context for logging
            MDC.put(MDC_REQUEST_ID, requestId);
            MDC.put(MDC_CLIENT_IP, getClientIp(request));
            MDC.put(MDC_USER_AGENT, truncate(request.getHeader("User-Agent"), 100));
            MDC.put(MDC_METHOD, request.getMethod());
            MDC.put(MDC_URI, request.getRequestURI());
            
            // Store in request attribute for access by other components
            request.setAttribute(MDC_REQUEST_ID, requestId);
            
            // Add request ID to response header
            response.setHeader(REQUEST_ID_HEADER, requestId);
            
            // Continue filter chain
            filterChain.doFilter(request, response);
            
        } finally {
            // Log request completion
            long duration = System.currentTimeMillis() - startTime;
            MDC.put("durationMs", String.valueOf(duration));
            
            // Clear MDC after request
            MDC.clear();
        }
    }

    /**
     * Extract request ID from header or generate new UUID
     */
    private String extractOrGenerateRequestId(HttpServletRequest request) {
        String requestId = request.getHeader(REQUEST_ID_HEADER);
        
        if (StringUtils.hasText(requestId)) {
            // Validate and sanitize provided ID (max 64 chars, alphanumeric + dashes)
            if (requestId.length() <= 64 && requestId.matches("^[a-zA-Z0-9-]+$")) {
                return requestId;
            }
        }
        
        // Generate new UUID
        return UUID.randomUUID().toString();
    }

    /**
     * Get client IP address, considering proxy headers
     */
    private String getClientIp(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        
        if (StringUtils.hasText(xForwardedFor)) {
            // X-Forwarded-For can contain multiple IPs: client, proxy1, proxy2
            // First IP is the original client
            return xForwardedFor.split(",")[0].trim();
        }
        
        String xRealIp = request.getHeader("X-Real-IP");
        if (StringUtils.hasText(xRealIp)) {
            return xRealIp;
        }
        
        return request.getRemoteAddr();
    }

    /**
     * Truncate string to max length
     */
    private String truncate(String value, int maxLength) {
        if (value == null) {
            return "unknown";
        }
        return value.length() <= maxLength ? value : value.substring(0, maxLength) + "...";
    }
}
