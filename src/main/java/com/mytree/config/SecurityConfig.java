package com.mytree.config;

import com.mytree.auth.security.FirebaseAuthFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Spring Security Configuration for MyTree Backend
 * 
 * - Firebase Auth integration with JWT token validation
 * - Role-based access control (ADMIN, VENDOR, FIELD_WORKER, PUBLIC)
 * - Stateless API security
 * 
 * @author MyTree Team
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
@RequiredArgsConstructor
public class SecurityConfig {

    private final FirebaseAuthFilter firebaseAuthFilter;

    /**
     * Public endpoints that don't require authentication
     */
    private static final String[] PUBLIC_ENDPOINTS = {
        // Health & Info
        "/health",
        "/api/info",
        
        // Swagger/OpenAPI
        "/swagger-ui/**",
        "/swagger-ui.html",
        "/api-docs/**",
        "/v3/api-docs/**",
        
        // Actuator
        "/actuator/**",
        
        // Public APIs (no auth required)
        "/api/qr/**",           // QR scan fetch
        "/api/stats/**",        // Public stats
    };

    /**
     * Read-only public endpoints (GET only)
     */
    private static final String[] PUBLIC_GET_ENDPOINTS = {
        "/api/map/trees",       // Map queries
        "/api/plantings/**",    // Tree profiles (with privacy)
    };

    /**
     * Admin-only endpoints
     */
    private static final String[] ADMIN_ENDPOINTS = {
        "/api/admin/**",
    };

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // Disable CSRF (stateless API)
            .csrf(AbstractHttpConfigurer::disable)
            
            // Stateless session management
            .sessionManagement(session -> 
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )
            
            // Configure authorization rules
            .authorizeHttpRequests(auth -> auth
                // Public endpoints
                .requestMatchers(PUBLIC_ENDPOINTS).permitAll()
                
                // Public GET endpoints
                .requestMatchers(HttpMethod.GET, PUBLIC_GET_ENDPOINTS).permitAll()
                
                // OPTIONS requests for CORS
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                
                // Admin-only endpoints
                .requestMatchers(ADMIN_ENDPOINTS).hasRole("ADMIN")
                
                // Vendor endpoints
                .requestMatchers("/api/vendor/**").hasAnyRole("ADMIN", "VENDOR")
                
                // Field worker endpoints
                .requestMatchers("/api/fieldwork/**").hasAnyRole("ADMIN", "VENDOR", "FIELD_WORKER")
                
                // All other requests require authentication
                .anyRequest().authenticated()
            )
            
            // Add Firebase Auth filter before UsernamePasswordAuthenticationFilter
            .addFilterBefore(firebaseAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
