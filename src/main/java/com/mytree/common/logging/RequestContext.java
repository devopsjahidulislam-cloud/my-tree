package com.mytree.common.logging;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.MDC;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Optional;

/**
 * Request Context Utility
 * 
 * Provides access to current request context including:
 * - Request ID for correlation
 * - Current user ID (set by authentication filter)
 * - Client IP address
 * 
 * Thread-safe: Uses MDC which is thread-local.
 * 
 * @author MyTree Team
 * @since 1.0.0
 */
public final class RequestContext {

    private RequestContext() {
        // Utility class - prevent instantiation
    }

    /**
     * Get current request ID (correlation ID)
     * 
     * @return request ID or "unknown" if not in request context
     */
    public static String getRequestId() {
        String requestId = MDC.get(RequestTraceFilter.MDC_REQUEST_ID);
        return requestId != null ? requestId : "unknown";
    }

    /**
     * Get current user ID if authenticated
     * 
     * @return Optional containing user ID if authenticated
     */
    public static Optional<String> getUserId() {
        return Optional.ofNullable(MDC.get(RequestTraceFilter.MDC_USER_ID));
    }

    /**
     * Set user ID in MDC (called by auth filter after authentication)
     * 
     * @param userId authenticated user's ID
     */
    public static void setUserId(String userId) {
        if (userId != null) {
            MDC.put(RequestTraceFilter.MDC_USER_ID, userId);
        }
    }

    /**
     * Get client IP address
     * 
     * @return client IP or "unknown" if not available
     */
    public static String getClientIp() {
        String clientIp = MDC.get(RequestTraceFilter.MDC_CLIENT_IP);
        return clientIp != null ? clientIp : "unknown";
    }

    /**
     * Get current HTTP request if available
     * 
     * @return Optional containing HttpServletRequest
     */
    public static Optional<HttpServletRequest> getCurrentRequest() {
        try {
            ServletRequestAttributes attrs = (ServletRequestAttributes) 
                RequestContextHolder.getRequestAttributes();
            return Optional.ofNullable(attrs).map(ServletRequestAttributes::getRequest);
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    /**
     * Check if we're currently in a request context
     * 
     * @return true if in request context
     */
    public static boolean isInRequestContext() {
        return RequestContextHolder.getRequestAttributes() != null;
    }
}
