package com.mytree.users.dto;

import com.mytree.users.entity.UserEntity;
import com.mytree.users.entity.UserRole;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.UUID;

/**
 * Response DTO for user details
 */
@Data
@Builder
public class UserResponse {
    private UUID id;
    private String firebaseUid;
    private String phoneNumber;
    private String email;
    private String name;
    private String avatarUrl;
    private UserRole role;
    private Instant createdAt;
    private Instant lastLoginAt;

    public static UserResponse from(UserEntity entity) {
        return UserResponse.builder()
                .id(entity.getId())
                .firebaseUid(entity.getFirebaseUid())
                .phoneNumber(entity.getPhoneE164())
                .email(entity.getEmail())
                .name(entity.getName())
                .avatarUrl(entity.getAvatarUrl())
                .role(entity.getRole())
                .createdAt(entity.getCreatedAt())
                .lastLoginAt(entity.getLastLoginAt())
                .build();
    }
}
