package com.mytree.common.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Security Headers Filter
 * 
 * Adds OWASP-recommended security headers to all responses.
 * These headers help protect against common web vulnerabilities.
 * 
 * Headers added:
 * - X-Content-Type-Options: nosniff (prevents MIME sniffing)
 * - X-Frame-Options: DENY (prevents clickjacking)
 * - X-XSS-Protection: 0 (disabled in favor of CSP)
 * - Content-Security-Policy: default-src 'self' (restricts resource loading)
 * - Referrer-Policy: strict-origin-when-cross-origin
 * - Permissions-Policy: restricts browser features
 * - Cache-Control: no-store for API responses
 * - Strict-Transport-Security: HTTPS enforcement (in prod)
 * 
 * @author MyTree Team
 * @since 1.0.0
 * @see <a href="https://owasp.org/www-project-secure-headers/">OWASP Secure Headers</a>
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 1)
public class SecurityHeadersFilter extends OncePerRequestFilter {

    @Value("${mytree.security.hsts-enabled:false}")
    private boolean hstsEnabled;

    @Value("${mytree.security.hsts-max-age:31536000}")
    private long hstsMaxAge;

    @Value("${mytree.security.csp-enabled:true}")
    private boolean cspEnabled;

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {

        // ===== Prevent MIME Type Sniffing =====
        // Prevents browsers from trying to guess the content type
        response.setHeader("X-Content-Type-Options", "nosniff");

        // ===== Prevent Clickjacking =====
        // Prevents the page from being rendered in a frame/iframe
        response.setHeader("X-Frame-Options", "DENY");

        // ===== XSS Protection =====
        // Disabled in favor of CSP (modern approach)
        // Setting to 0 as per Mozilla recommendation
        response.setHeader("X-XSS-Protection", "0");

        // ===== Content Security Policy =====
        if (cspEnabled) {
            // For API backend, we use a restrictive policy
            // Adjust if serving static content
            response.setHeader("Content-Security-Policy", 
                    "default-src 'self'; " +
                    "frame-ancestors 'none'; " +
                    "form-action 'self'; " +
                    "base-uri 'self'"
            );
        }

        // ===== Referrer Policy =====
        // Controls how much referrer info is shared
        response.setHeader("Referrer-Policy", "strict-origin-when-cross-origin");

        // ===== Permissions Policy =====
        // Restricts browser features that can be used
        response.setHeader("Permissions-Policy", 
                "accelerometer=(), " +
                "camera=(), " +
                "geolocation=(), " +
                "gyroscope=(), " +
                "magnetometer=(), " +
                "microphone=(), " +
                "payment=(), " +
                "usb=()"
        );

        // ===== Cache Control for API =====
        // Prevent caching of API responses by default
        // Individual endpoints can override if needed
        if (isApiRequest(request)) {
            response.setHeader("Cache-Control", "no-store, no-cache, must-revalidate, proxy-revalidate");
            response.setHeader("Pragma", "no-cache");
            response.setHeader("Expires", "0");
        }

        // ===== HSTS (Production Only) =====
        // Forces HTTPS for future requests
        if (hstsEnabled) {
            response.setHeader("Strict-Transport-Security", 
                    "max-age=" + hstsMaxAge + "; includeSubDomains; preload"
            );
        }

        // ===== X-Permitted-Cross-Domain-Policies =====
        // Prevents Adobe Flash/PDF cross-domain data loading
        response.setHeader("X-Permitted-Cross-Domain-Policies", "none");

        // ===== Cross-Origin Headers =====
        // Additional protection for cross-origin requests
        response.setHeader("Cross-Origin-Embedder-Policy", "require-corp");
        response.setHeader("Cross-Origin-Opener-Policy", "same-origin");
        response.setHeader("Cross-Origin-Resource-Policy", "same-origin");

        filterChain.doFilter(request, response);
    }

    /**
     * Check if this is an API request
     */
    private boolean isApiRequest(HttpServletRequest request) {
        String uri = request.getRequestURI();
        return uri.startsWith("/api") || uri.startsWith("/health");
    }
}
