package com.mytree.auth.service;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.FirebaseToken;
import com.mytree.auth.dto.FirebaseUserInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;

/**
 * Service for verifying Firebase ID tokens
 * 
 * When Firebase is disabled (dev mode), uses mock token verification
 * for local testing without Firebase credentials.
 */
@Slf4j
@Service
public class FirebaseTokenService {

    private final FirebaseAuth firebaseAuth;

    @Value("${mytree.firebase.enabled:true}")
    private boolean firebaseEnabled;

    @Autowired
    public FirebaseTokenService(@Nullable FirebaseAuth firebaseAuth) {
        this.firebaseAuth = firebaseAuth;
    }

    /**
     * Verify Firebase ID token and extract user info
     * 
     * @param idToken Firebase ID token from client
     * @return FirebaseUserInfo containing uid, phone, email, name
     * @throws IllegalArgumentException if token is invalid
     */
    public FirebaseUserInfo verifyToken(String idToken) {
        if (!firebaseEnabled || firebaseAuth == null) {
            log.debug("🔧 Firebase disabled - using mock token verification");
            return mockVerifyToken(idToken);
        }

        try {
            FirebaseToken decodedToken = firebaseAuth.verifyIdToken(idToken);
            
            String uid = decodedToken.getUid();
            String phone = (String) decodedToken.getClaims().get("phone_number");
            String email = decodedToken.getEmail();
            String name = decodedToken.getName();
            String picture = decodedToken.getPicture();

            log.debug("✅ Token verified for Firebase UID: {}", uid);

            return FirebaseUserInfo.builder()
                    .uid(uid)
                    .phoneNumber(phone)
                    .email(email)
                    .name(name)
                    .picture(picture)
                    .build();

        } catch (FirebaseAuthException e) {
            log.warn("❌ Invalid Firebase token: {}", e.getMessage());
            throw new IllegalArgumentException("Invalid Firebase ID token", e);
        }
    }

    /**
     * Mock token verification for development/testing
     * 
     * Token format for mock: "mock-token-{uid}" or "test-{uid}"
     * Example: "mock-token-user123" -> uid = "user123"
     * 
     * For testing specific roles, use: "mock-token-admin-{uid}" etc.
     */
    private FirebaseUserInfo mockVerifyToken(String idToken) {
        if (idToken == null || idToken.isBlank()) {
            throw new IllegalArgumentException("Token cannot be empty");
        }

        // Handle mock tokens for development
        if (idToken.startsWith("mock-token-") || idToken.startsWith("test-")) {
            String[] parts = idToken.replace("mock-token-", "").replace("test-", "").split("-");
            String uid = parts.length > 0 ? parts[parts.length - 1] : "mock-user";
            
            log.info("🔧 Mock auth: Generated user with UID: {}", uid);
            
            return FirebaseUserInfo.builder()
                    .uid("mock-" + uid)
                    .phoneNumber("+8801700000000")
                    .email("mock-" + uid + "@mytree.space")
                    .name("Mock User " + uid)
                    .build();
        }

        // For any other token in dev mode, create a deterministic mock user
        String mockUid = "dev-" + Math.abs(idToken.hashCode());
        
        return FirebaseUserInfo.builder()
                .uid(mockUid)
                .phoneNumber("+8801700000001")
                .email(mockUid + "@mytree.space")
                .name("Dev User")
                .build();
    }

    /**
     * Check if Firebase is enabled
     */
    public boolean isFirebaseEnabled() {
        return firebaseEnabled && firebaseAuth != null;
    }
}
