package com.mytree.users.service;

import com.mytree.auth.dto.FirebaseUserInfo;
import com.mytree.common.exception.NotFoundException;
import com.mytree.users.dto.UpdateProfileRequest;
import com.mytree.users.entity.UserEntity;
import com.mytree.users.entity.UserRole;
import com.mytree.users.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit Tests for UserService
 * 
 * Tests user management operations with mocked dependencies.
 * 
 * @author MyTree Team
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("UserService Unit Tests")
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    private UserEntity testUser;
    private FirebaseUserInfo testFirebaseUser;

    @BeforeEach
    void setUp() {
        testUser = UserEntity.builder()
                .id(UUID.randomUUID())
                .firebaseUid("firebase-uid-123")
                .name("Test User")
                .phoneE164("+8801700000001")
                .email("test@example.com")
                .role(UserRole.PUBLIC)
                .isActive(true)
                .createdAt(Instant.now())
                .build();

        testFirebaseUser = FirebaseUserInfo.builder()
                .uid("firebase-uid-456")
                .name("Firebase User")
                .phoneNumber("+8801700000002")
                .email("firebase@example.com")
                .build();
    }

    // ============================================
    // findById Tests
    // ============================================
    @Nested
    @DisplayName("findById()")
    class FindByIdTests {

        @Test
        @DisplayName("should return user when found")
        void shouldReturnUserWhenFound() {
            // Given
            when(userRepository.findById(testUser.getId())).thenReturn(Optional.of(testUser));

            // When
            UserEntity result = userService.findById(testUser.getId());

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getId()).isEqualTo(testUser.getId());
            assertThat(result.getName()).isEqualTo(testUser.getName());
            verify(userRepository).findById(testUser.getId());
        }

        @Test
        @DisplayName("should throw NotFoundException when user not found")
        void shouldThrowNotFoundExceptionWhenUserNotFound() {
            // Given
            UUID nonExistentId = UUID.randomUUID();
            when(userRepository.findById(nonExistentId)).thenReturn(Optional.empty());

            // When/Then
            assertThatThrownBy(() -> userService.findById(nonExistentId))
                    .isInstanceOf(NotFoundException.class)
                    .hasMessageContaining("User not found");
        }
    }

    // ============================================
    // findByFirebaseUid Tests
    // ============================================
    @Nested
    @DisplayName("findByFirebaseUid()")
    class FindByFirebaseUidTests {

        @Test
        @DisplayName("should return user when found by Firebase UID")
        void shouldReturnUserWhenFoundByFirebaseUid() {
            // Given
            when(userRepository.findByFirebaseUid("firebase-uid-123"))
                    .thenReturn(Optional.of(testUser));

            // When
            UserEntity result = userService.findByFirebaseUid("firebase-uid-123");

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getFirebaseUid()).isEqualTo("firebase-uid-123");
        }

        @Test
        @DisplayName("should throw NotFoundException when Firebase UID not found")
        void shouldThrowNotFoundExceptionWhenFirebaseUidNotFound() {
            // Given
            when(userRepository.findByFirebaseUid("non-existent-uid"))
                    .thenReturn(Optional.empty());

            // When/Then
            assertThatThrownBy(() -> userService.findByFirebaseUid("non-existent-uid"))
                    .isInstanceOf(NotFoundException.class)
                    .hasMessageContaining("Firebase UID");
        }
    }

    // ============================================
    // findOrCreateByFirebaseUid Tests
    // ============================================
    @Nested
    @DisplayName("findOrCreateByFirebaseUid()")
    class FindOrCreateByFirebaseUidTests {

        @Test
        @DisplayName("should return existing user when Firebase UID exists")
        void shouldReturnExistingUserWhenFirebaseUidExists() {
            // Given
            when(userRepository.findByFirebaseUid("firebase-uid-123"))
                    .thenReturn(Optional.of(testUser));

            FirebaseUserInfo existingFirebaseUser = FirebaseUserInfo.builder()
                    .uid("firebase-uid-123")
                    .name("Updated Name")
                    .build();

            // When
            UserEntity result = userService.findOrCreateByFirebaseUid(existingFirebaseUser);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getId()).isEqualTo(testUser.getId());
            verify(userRepository, never()).save(any(UserEntity.class));
        }

        @Test
        @DisplayName("should create new user when Firebase UID doesn't exist")
        void shouldCreateNewUserWhenFirebaseUidDoesNotExist() {
            // Given
            when(userRepository.findByFirebaseUid("firebase-uid-456"))
                    .thenReturn(Optional.empty());

            UserEntity newUser = UserEntity.builder()
                    .id(UUID.randomUUID())
                    .firebaseUid("firebase-uid-456")
                    .name("Firebase User")
                    .phoneE164("+8801700000002")
                    .email("firebase@example.com")
                    .role(UserRole.PUBLIC)
                    .isActive(true)
                    .build();

            when(userRepository.save(any(UserEntity.class))).thenReturn(newUser);

            // When
            UserEntity result = userService.findOrCreateByFirebaseUid(testFirebaseUser);

            // Then
            assertThat(result).isNotNull();
            
            ArgumentCaptor<UserEntity> captor = ArgumentCaptor.forClass(UserEntity.class);
            verify(userRepository).save(captor.capture());
            
            UserEntity savedUser = captor.getValue();
            assertThat(savedUser.getFirebaseUid()).isEqualTo("firebase-uid-456");
            assertThat(savedUser.getRole()).isEqualTo(UserRole.PUBLIC);
            assertThat(savedUser.getIsActive()).isTrue();
        }
    }

    // ============================================
    // updateProfile Tests
    // ============================================
    @Nested
    @DisplayName("updateProfile()")
    class UpdateProfileTests {

        @Test
        @DisplayName("should update user name")
        void shouldUpdateUserName() {
            // Given
            when(userRepository.findById(testUser.getId())).thenReturn(Optional.of(testUser));
            when(userRepository.save(any(UserEntity.class))).thenReturn(testUser);

            UpdateProfileRequest request = new UpdateProfileRequest();
            request.setName("New Name");

            // When
            UserEntity result = userService.updateProfile(testUser.getId(), request);

            // Then
            assertThat(result).isNotNull();
            verify(userRepository).save(any(UserEntity.class));
        }

        @Test
        @DisplayName("should update avatar URL")
        void shouldUpdateAvatarUrl() {
            // Given
            when(userRepository.findById(testUser.getId())).thenReturn(Optional.of(testUser));
            when(userRepository.save(any(UserEntity.class))).thenReturn(testUser);

            UpdateProfileRequest request = new UpdateProfileRequest();
            request.setAvatarUrl("https://example.com/avatar.jpg");

            // When
            UserEntity result = userService.updateProfile(testUser.getId(), request);

            // Then
            assertThat(result).isNotNull();
            verify(userRepository).save(any(UserEntity.class));
        }

        @Test
        @DisplayName("should throw NotFoundException when user not found")
        void shouldThrowNotFoundExceptionWhenUpdatingNonExistentUser() {
            // Given
            UUID nonExistentId = UUID.randomUUID();
            when(userRepository.findById(nonExistentId)).thenReturn(Optional.empty());

            UpdateProfileRequest request = new UpdateProfileRequest();
            request.setName("New Name");

            // When/Then
            assertThatThrownBy(() -> userService.updateProfile(nonExistentId, request))
                    .isInstanceOf(NotFoundException.class);
        }
    }

    // ============================================
    // isAdmin Tests
    // ============================================
    @Nested
    @DisplayName("Role Checking")
    class RoleCheckingTests {

        @Test
        @DisplayName("should identify ADMIN role")
        void shouldIdentifyAdminRole() {
            // Given
            testUser.setRole(UserRole.ADMIN);

            // Then
            assertThat(testUser.getRole()).isEqualTo(UserRole.ADMIN);
            assertThat(testUser.getRole().name()).isEqualTo("ADMIN");
        }

        @Test
        @DisplayName("should identify VENDOR role")
        void shouldIdentifyVendorRole() {
            // Given
            testUser.setRole(UserRole.VENDOR);

            // Then
            assertThat(testUser.getRole()).isEqualTo(UserRole.VENDOR);
        }

        @Test
        @DisplayName("should identify FIELD_WORKER role")
        void shouldIdentifyFieldWorkerRole() {
            // Given
            testUser.setRole(UserRole.FIELD_WORKER);

            // Then
            assertThat(testUser.getRole()).isEqualTo(UserRole.FIELD_WORKER);
        }
    }
}
