package com.mytree.users.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

/**
 * Response DTO for user profile
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserProfileResponse {
    
    /**
     * User's unique ID
     */
    private UUID id;
    
    /**
     * User's display name
     */
    private String name;
    
    /**
     * Phone number in E.164 format
     */
    private String phoneE164;
    
    /**
     * Email address
     */
    private String email;
    
    /**
     * Profile picture URL
     */
    private String avatarUrl;
    
    /**
     * User's role (ADMIN, VENDOR, FIELD_WORKER, PUBLIC)
     */
    private String role;
    
    /**
     * Account creation timestamp
     */
    private Instant createdAt;
}
