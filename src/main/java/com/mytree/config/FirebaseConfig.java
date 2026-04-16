package com.mytree.config;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.auth.FirebaseAuth;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;

import java.io.IOException;
import java.io.InputStream;

/**
 * Firebase Admin SDK Configuration
 * 
 * Initializes Firebase Admin SDK for server-side token verification.
 * Requires firebase-service-account.json in resources/firebase/
 */
@Slf4j
@Configuration
public class FirebaseConfig {

    @Value("${mytree.firebase.credentials-path:firebase/firebase-service-account.json}")
    private String credentialsPath;

    @Value("${mytree.firebase.project-id:}")
    private String projectId;

    @Value("${mytree.firebase.enabled:true}")
    private boolean firebaseEnabled;

    @PostConstruct
    public void initialize() {
        if (!firebaseEnabled) {
            log.warn("⚠️ Firebase is DISABLED. Authentication will use mock mode.");
            return;
        }

        try {
            if (FirebaseApp.getApps().isEmpty()) {
                ClassPathResource resource = new ClassPathResource(credentialsPath);
                
                if (!resource.exists()) {
                    log.warn("⚠️ Firebase credentials file not found at: {}. Running in mock auth mode.", credentialsPath);
                    return;
                }

                InputStream serviceAccount = resource.getInputStream();

                FirebaseOptions options = FirebaseOptions.builder()
                        .setCredentials(GoogleCredentials.fromStream(serviceAccount))
                        .setProjectId(projectId.isEmpty() ? null : projectId)
                        .build();

                FirebaseApp.initializeApp(options);
                log.info("✅ Firebase Admin SDK initialized successfully");
            }
        } catch (IOException e) {
            log.error("❌ Failed to initialize Firebase Admin SDK: {}", e.getMessage());
            throw new RuntimeException("Firebase initialization failed", e);
        }
    }

    /**
     * FirebaseAuth bean for token verification
     */
    @Bean
    public FirebaseAuth firebaseAuth() {
        if (!firebaseEnabled || FirebaseApp.getApps().isEmpty()) {
            log.warn("⚠️ FirebaseAuth bean not available - using mock auth");
            return null;
        }
        return FirebaseAuth.getInstance();
    }
}
