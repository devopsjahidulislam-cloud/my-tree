package com.mytree.users.service;

import com.mytree.auth.dto.FirebaseUserInfo;
import com.mytree.common.exception.NotFoundException;
import com.mytree.users.dto.UpdateProfileRequest;
import com.mytree.users.dto.UserProfileResponse;
import com.mytree.users.dto.UserResponse;
import com.mytree.users.entity.UserEntity;
import com.mytree.users.entity.UserRole;
import com.mytree.users.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

/**
 * Service for user-related operations
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    /**
     * Find user by ID
     */
    public UserEntity findById(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("User not found with ID: " + id));
    }

    /**
     * Find user by Firebase UID
     */
    public UserEntity findByFirebaseUid(String firebaseUid) {
        return userRepository.findByFirebaseUid(firebaseUid)
                .orElseThrow(() -> new NotFoundException("User not found with Firebase UID: " + firebaseUid));
    }

    /**
     * Find or create user by Firebase UID
     * 
     * Called during authentication to ensure local user exists
     */
    @Transactional
    public UserEntity findOrCreateByFirebaseUid(FirebaseUserInfo firebaseUser) {
        return userRepository.findByFirebaseUid(firebaseUser.getUid())
                .map(existingUser -> {
                    // Update last login
                    updateLastLogin(existingUser.getId());
                    return existingUser;
                })
                .orElseGet(() -> createUserFromFirebase(firebaseUser));
    }

    /**
     * Create a new user from Firebase info
     */
    @Transactional
    public UserEntity createUserFromFirebase(FirebaseUserInfo firebaseUser) {
        log.info("Creating new user for Firebase UID: {}", firebaseUser.getUid());

        UserEntity user = UserEntity.builder()
                .firebaseUid(firebaseUser.getUid())
                .name(firebaseUser.getName())
                .phoneE164(firebaseUser.getPhoneNumber())
                .email(firebaseUser.getEmail())
                .avatarUrl(firebaseUser.getPicture())
                .role(UserRole.PUBLIC)  // Default role
                .isActive(true)
                .lastLoginAt(Instant.now())
                .build();

        UserEntity savedUser = userRepository.save(user);
        log.info("✅ Created new user with ID: {}", savedUser.getId());

        return savedUser;
    }

    /**
     * Update user's last login timestamp
     */
    @Transactional
    public void updateLastLogin(UUID userId) {
        userRepository.updateLastLoginAt(userId, Instant.now());
    }

    /**
     * Update user profile
     */
    @Transactional
    public UserEntity updateProfile(UUID userId, UpdateProfileRequest request) {
        UserEntity user = findById(userId);

        if (request.getName() != null) {
            user.setName(request.getName());
        }

        if (request.getAvatarUrl() != null) {
            user.setAvatarUrl(request.getAvatarUrl());
        }

        UserEntity savedUser = userRepository.save(user);
        log.info("✅ Updated profile for user: {}", userId);

        return savedUser;
    }

    /**
     * Update user role (Admin only)
     */
    @Transactional
    public void updateRole(UUID userId, UserRole newRole) {
        if (!userRepository.existsById(userId)) {
            throw new NotFoundException("User not found with ID: " + userId);
        }

        userRepository.updateRole(userId, newRole);
        log.info("✅ Updated role for user {} to {}", userId, newRole);
    }

    /**
     * Deactivate user (Admin only)
     */
    @Transactional
    public void deactivateUser(UUID userId) {
        if (!userRepository.existsById(userId)) {
            throw new NotFoundException("User not found with ID: " + userId);
        }

        userRepository.deactivateUser(userId);
        log.info("✅ Deactivated user: {}", userId);
    }

    /**
     * Convert UserEntity to UserProfileResponse DTO
     */
    public UserProfileResponse toProfileResponse(UserEntity user) {
        return UserProfileResponse.builder()
                .id(user.getId())
                .name(user.getName())
                .phoneE164(user.getPhoneE164())
                .email(user.getEmail())
                .avatarUrl(user.getAvatarUrl())
                .role(user.getRole().name())
                .createdAt(user.getCreatedAt())
                .build();
    }

    /**
     * Get user count by role
     */
    public long countByRole(UserRole role) {
        return userRepository.countByRole(role);
    }

    /**
     * Get total active users count
     */
    public long countActiveUsers() {
        return userRepository.countByIsActiveTrue();
    }

    /**
     * Get user by ID as UserResponse DTO
     */
    public UserResponse getUserById(UUID userId) {
        UserEntity user = findById(userId);
        return UserResponse.from(user);
    }

    /**
     * Assign role to user (Admin only)
     * Returns UserResponse with updated role
     */
    @Transactional
    public UserResponse assignRole(UUID userId, String roleName) {
        UserRole newRole;
        try {
            newRole = UserRole.valueOf(roleName.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid role: " + roleName + ". Valid roles: ADMIN, VENDOR, FIELD_WORKER, PUBLIC");
        }

        // Prevent assigning ADMIN role via this endpoint for security
        if (newRole == UserRole.ADMIN) {
            throw new IllegalArgumentException("Cannot assign ADMIN role via this endpoint");
        }

        UserEntity user = findById(userId);
        user.setRole(newRole);
        UserEntity savedUser = userRepository.save(user);

        log.info("✅ Assigned role {} to user {}", newRole, userId);
        return UserResponse.from(savedUser);
    }
}
