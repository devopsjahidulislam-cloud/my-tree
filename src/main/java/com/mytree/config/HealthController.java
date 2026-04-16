package com.mytree.config;

import com.mytree.common.api.ApiResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

/**
 * Health and Info Controller
 * 
 * Provides health check and API information endpoints.
 * 
 * @author MyTree Team
 */
@RestController
public class HealthController {

    @Value("${mytree.app.name:MyTree}")
    private String appName;

    @Value("${mytree.app.version:1.0.0}")
    private String appVersion;

    @Value("${spring.profiles.active:default}")
    private String activeProfile;

    /**
     * Health Check Endpoint
     * 
     * GET /health
     * 
     * Returns the health status of the application.
     * Used by load balancers and monitoring systems.
     */
    @GetMapping("/health")
    public ApiResponse<Map<String, Object>> health() {
        Map<String, Object> healthData = new HashMap<>();
        healthData.put("status", "UP");
        healthData.put("timestamp", Instant.now());
        healthData.put("application", appName);
        
        return ApiResponse.success(healthData);
    }

    /**
     * API Info Endpoint
     * 
     * GET /api/info
     * 
     * Returns basic information about the API.
     */
    @GetMapping("/api/info")
    public ApiResponse<Map<String, Object>> info() {
        Map<String, Object> infoData = new HashMap<>();
        infoData.put("name", appName);
        infoData.put("version", appVersion);
        infoData.put("profile", activeProfile);
        infoData.put("description", "MyTree Backend API - Tree Planting Verification System");
        
        // API endpoints summary
        Map<String, String> endpoints = new HashMap<>();
        endpoints.put("health", "GET /health");
        endpoints.put("info", "GET /api/info");
        endpoints.put("docs", "GET /swagger-ui.html");
        endpoints.put("apiDocs", "GET /api-docs");
        infoData.put("endpoints", endpoints);
        
        // Contact info
        Map<String, String> contact = new HashMap<>();
        contact.put("website", "https://mytree.space");
        contact.put("support", "support@mytree.space");
        infoData.put("contact", contact);
        
        return ApiResponse.success(infoData);
    }
}
