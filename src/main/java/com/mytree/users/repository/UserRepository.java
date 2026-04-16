package com.mytree.users.repository;

import com.mytree.users.entity.UserEntity;
import com.mytree.users.entity.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for User entity operations
 */
@Repository
public interface UserRepository extends JpaRepository<UserEntity, UUID> {

    /**
     * Find user by Firebase UID
     */
    Optional<UserEntity> findByFirebaseUid(String firebaseUid);

    /**
     * Check if user exists by Firebase UID
     */
    boolean existsByFirebaseUid(String firebaseUid);

    /**
     * Find user by phone number (E.164 format)
     */
    Optional<UserEntity> findByPhoneE164(String phoneE164);

    /**
     * Find user by email
     */
    Optional<UserEntity> findByEmail(String email);

    /**
     * Find all users with a specific role
     */
    List<UserEntity> findByRole(UserRole role);

    /**
     * Find all active users
     */
    List<UserEntity> findByIsActiveTrue();

    /**
     * Count users by role
     */
    long countByRole(UserRole role);

    /**
     * Count active users
     */
    long countByIsActiveTrue();

    /**
     * Update last login timestamp
     */
    @Modifying
    @Query("UPDATE UserEntity u SET u.lastLoginAt = :timestamp WHERE u.id = :userId")
    int updateLastLoginAt(@Param("userId") UUID userId, @Param("timestamp") Instant timestamp);

    /**
     * Update user role
     */
    @Modifying
    @Query("UPDATE UserEntity u SET u.role = :role WHERE u.id = :userId")
    int updateRole(@Param("userId") UUID userId, @Param("role") UserRole role);

    /**
     * Deactivate user
     */
    @Modifying
    @Query("UPDATE UserEntity u SET u.isActive = false WHERE u.id = :userId")
    int deactivateUser(@Param("userId") UUID userId);

    /**
     * Find users created after a specific date
     */
    List<UserEntity> findByCreatedAtAfter(Instant timestamp);
}
