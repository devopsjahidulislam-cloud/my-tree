package com.mytree.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Spring Security Configuration for MyTree Backend
 * 
 * Phase 1: Basic setup with public endpoints
 * Phase 2: Firebase Auth integration will be added
 * 
 * @author MyTree Team
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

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
                
                // All other requests require authentication
                // (Will be enforced after Firebase Auth is added in M2)
                .anyRequest().permitAll() // TODO: Change to .authenticated() in M2
            );

        // TODO: Add Firebase Auth filter in M2
        // http.addFilterBefore(firebaseAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
