package com.mytree.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * OpenAPI/Swagger Configuration
 * 
 * Configures API documentation for MyTree Backend.
 * 
 * @author MyTree Team
 */
@Configuration
public class OpenApiConfig {

    @Value("${mytree.app.version:1.0.0}")
    private String appVersion;

    @Value("${mytree.app.base-url:http://localhost:8080}")
    private String baseUrl;

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
            .info(apiInfo())
            .servers(List.of(
                new Server().url(baseUrl).description("Current Server")
            ))
            .components(new Components()
                .addSecuritySchemes("bearerAuth", new SecurityScheme()
                    .type(SecurityScheme.Type.HTTP)
                    .scheme("bearer")
                    .bearerFormat("Firebase ID Token")
                    .description("Firebase ID Token from Phone OTP authentication")
                )
            )
            .addSecurityItem(new SecurityRequirement().addList("bearerAuth"));
    }

    private Info apiInfo() {
        return new Info()
            .title("🌳 MyTree API")
            .version(appVersion)
            .description("""
                **MyTree Backend API** - Tree Planting Verification System
                
                QR + GPS + Photo + AI Verification দিয়ে গাছ লাগানোর verifiable record তৈরি।
                
                ## Features
                - 📱 Firebase Phone OTP Authentication
                - 🏷️ QR Code Generation (Single/Batch)
                - 🌱 Tree Planting Submission
                - 🤖 AI Photo Verification (Gemini)
                - 🗺️ Map Queries
                - 📊 Statistics & Dashboard
                
                ## Roles
                - **ADMIN**: Full access, manual review
                - **VENDOR**: QR generation, reference photos
                - **FIELD_WORKER**: Planting submissions
                - **PUBLIC**: View verified trees
                
                ## Authentication
                Use Firebase ID Token in Authorization header:
                ```
                Authorization: Bearer <firebase_id_token>
                ```
                """)
            .contact(new Contact()
                .name("MyTree Support")
                .url("https://mytree.space")
                .email("support@mytree.space")
            )
            .license(new License()
                .name("MIT License")
                .url("https://opensource.org/licenses/MIT")
            );
    }
}
