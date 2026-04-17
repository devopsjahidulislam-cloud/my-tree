package com.mytree.auth.security;

import com.mytree.auth.dto.FirebaseUserInfo;
import com.mytree.auth.service.FirebaseTokenService;
import com.mytree.common.logging.RequestContext;
import com.mytree.users.entity.UserEntity;
import com.mytree.users.service.UserService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

/**
 * Firebase Authentication Filter
 * 
 * Intercepts requests with Authorization: Bearer {firebase-id-token}
 * Validates the token and sets up Spring Security context with user details.
 * 
 * Features:
 * - Firebase ID token verification
 * - Auto-creation of local user on first login
 * - MDC context enrichment for request tracing
 * - Graceful error handling (doesn't block unauthenticated requests)
 * 
 * @author MyTree Team
 * @since 1.0.0
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class FirebaseAuthFilter extends OncePerRequestFilter {

    private final FirebaseTokenService firebaseTokenService;
    private final UserService userService;

    private static final String AUTHORIZATION_HEADER = "Authorization";
    private static final String BEARER_PREFIX = "Bearer ";

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {
        
        try {
            String token = extractToken(request);

            if (token != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                // Verify Firebase token
                FirebaseUserInfo firebaseUser = firebaseTokenService.verifyToken(token);
                
                // Get or create local user
                UserEntity user = userService.findOrCreateByFirebaseUid(firebaseUser);
                
                // Add user ID to MDC for logging correlation
                RequestContext.setUserId(user.getId().toString());
                
                // Create authentication with user's role
                List<SimpleGrantedAuthority> authorities = Collections.singletonList(
                        new SimpleGrantedAuthority("ROLE_" + user.getRole().name())
                );

                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(user, null, authorities);
                
                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                
                SecurityContextHolder.getContext().setAuthentication(authentication);
                
                log.debug("✅ Authenticated user: {} with role: {}", user.getId(), user.getRole());
            }
        } catch (IllegalArgumentException e) {
            log.warn("❌ Authentication failed: {}", e.getMessage());
            // Don't throw - let the request continue without authentication
            // Security config will handle unauthorized access
        } catch (Exception e) {
            log.error("❌ Unexpected error during authentication", e);
        }

        filterChain.doFilter(request, response);
    }

    /**
     * Extract Bearer token from Authorization header
     */
    private String extractToken(HttpServletRequest request) {
        String bearerToken = request.getHeader(AUTHORIZATION_HEADER);
        
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith(BEARER_PREFIX)) {
            return bearerToken.substring(BEARER_PREFIX.length());
        }
        
        return null;
    }

    /**
     * Skip filter for certain paths (health check, public endpoints)
     */
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        
        // Skip authentication for public endpoints
        return path.equals("/health") ||
               path.equals("/api/info") ||
               path.startsWith("/swagger-ui") ||
               path.startsWith("/api-docs") ||
               path.startsWith("/v3/api-docs") ||
               path.equals("/favicon.ico");
    }
}
