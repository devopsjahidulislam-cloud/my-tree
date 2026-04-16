package com.mytree.users.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.UUID;

/**
 * User entity representing a MyTree user account
 * 
 * Linked to Firebase Authentication via firebase_uid.
 * Supports Role-Based Access Control (RBAC).
 */
@Entity
@Table(name = "users", indexes = {
        @Index(name = "idx_users_firebase_uid", columnList = "firebase_uid"),
        @Index(name = "idx_users_phone_e164", columnList = "phone_e164"),
        @Index(name = "idx_users_role", columnList = "role")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    /**
     * Firebase Authentication UID (unique identifier from Firebase)
     */
    @Column(name = "firebase_uid", nullable = false, unique = true, length = 128)
    private String firebaseUid;

    /**
     * User's display name
     */
    @Column(length = 255)
    private String name;

    /**
     * Phone number in E.164 format (e.g., +8801712345678)
     */
    @Column(name = "phone_e164", length = 20)
    private String phoneE164;

    /**
     * Email address (optional)
     */
    @Column(length = 255)
    private String email;

    /**
     * Profile picture URL
     */
    @Column(name = "avatar_url", length = 512)
    private String avatarUrl;

    /**
     * User role for RBAC (stored as VARCHAR in DB)
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private UserRole role = UserRole.PUBLIC;

    /**
     * Whether the user account is active
     */
    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    /**
     * Account creation timestamp
     */
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    /**
     * Last update timestamp
     */
    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    /**
     * Last login timestamp
     */
    @Column(name = "last_login_at")
    private Instant lastLoginAt;

    /**
     * Check if user has a specific role
     */
    public boolean hasRole(UserRole checkRole) {
        return this.role == checkRole;
    }

    /**
     * Check if user is an admin
     */
    public boolean isAdmin() {
        return this.role == UserRole.ADMIN;
    }

    /**
     * Check if user is a vendor
     */
    public boolean isVendor() {
        return this.role == UserRole.VENDOR;
    }

    /**
     * Check if user is a field worker
     */
    public boolean isFieldWorker() {
        return this.role == UserRole.FIELD_WORKER;
    }
}
