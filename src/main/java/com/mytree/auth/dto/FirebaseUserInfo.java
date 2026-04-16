package com.mytree.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO containing user information extracted from Firebase token
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FirebaseUserInfo {
    
    /**
     * Firebase User ID (unique identifier)
     */
    private String uid;
    
    /**
     * Phone number in E.164 format (e.g., +8801712345678)
     * This is the primary identifier for MyTree users
     */
    private String phoneNumber;
    
    /**
     * Email address (optional, may be null for phone-only auth)
     */
    private String email;
    
    /**
     * Display name from Firebase profile
     */
    private String name;
    
    /**
     * Profile picture URL from Firebase
     */
    private String picture;
}
