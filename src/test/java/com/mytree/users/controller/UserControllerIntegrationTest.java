package com.mytree.users.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mytree.users.dto.UpdateProfileRequest;
import com.mytree.users.entity.UserEntity;
import com.mytree.users.entity.UserRole;
import com.mytree.users.repository.UserRepository;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.UUID;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration Tests for UserController
 * 
 * Tests the complete request/response cycle including:
 * - Spring Security authentication
 * - Request validation
 * - Database operations
 * - Response format
 * 
 * Uses @Transactional for automatic rollback after each test.
 * 
 * @author MyTree Team
 * @since 1.0.0
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
@DisplayName("UserController Integration Tests")
class UserControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    private UserEntity testUser;

    @BeforeEach
    void setUp() {
        // Create and save test user
        testUser = UserEntity.builder()
                .firebaseUid("test-firebase-uid-" + UUID.randomUUID())
                .name("Test User")
                .phoneE164("+8801700000001")
                .email("test@mytree.space")
                .role(UserRole.PUBLIC)
                .isActive(true)
                .build();
        
        testUser = userRepository.save(testUser);

        // Set up security context
        setSecurityContext(testUser);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    /**
     * Helper method to set up security context with a user
     */
    private void setSecurityContext(UserEntity user) {
        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                user,
                null,
                Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()))
        );
        SecurityContextHolder.getContext().setAuthentication(auth);
    }

    // ============================================
    // GET /api/me Tests
    // ============================================
    @Nested
    @DisplayName("GET /api/me")
    class GetMyProfileTests {

        @Test
        @DisplayName("should return user profile when authenticated")
        void shouldReturnUserProfileWhenAuthenticated() throws Exception {
            // When
            ResultActions result = mockMvc.perform(get("/api/me")
                    .contentType(MediaType.APPLICATION_JSON));

            // Then
            result.andDo(print())
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data.id").value(testUser.getId().toString()))
                    .andExpect(jsonPath("$.data.name").value("Test User"))
                    .andExpect(jsonPath("$.data.phoneE164").value("+8801700000001"))
                    .andExpect(jsonPath("$.data.email").value("test@mytree.space"))
                    .andExpect(jsonPath("$.data.role").value("PUBLIC"));
        }

        @Test
        @DisplayName("should return 403 when not authenticated")
        void shouldReturn403WhenNotAuthenticated() throws Exception {
            // Clear security context
            SecurityContextHolder.clearContext();

            // When
            ResultActions result = mockMvc.perform(get("/api/me")
                    .contentType(MediaType.APPLICATION_JSON));

            // Then
            result.andDo(print())
                    .andExpect(status().isForbidden());
        }
    }

    // ============================================
    // PATCH /api/me Tests
    // ============================================
    @Nested
    @DisplayName("PATCH /api/me")
    class UpdateMyProfileTests {

        @Test
        @DisplayName("should update user name successfully")
        void shouldUpdateUserNameSuccessfully() throws Exception {
            // Given
            UpdateProfileRequest request = new UpdateProfileRequest();
            request.setName("Updated Name");

            // When
            ResultActions result = mockMvc.perform(patch("/api/me")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)));

            // Then
            result.andDo(print())
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data.name").value("Updated Name"));

            // Verify in database
            UserEntity updatedUser = userRepository.findById(testUser.getId()).orElseThrow();
            Assertions.assertEquals("Updated Name", updatedUser.getName());
        }

        @Test
        @DisplayName("should update avatar URL successfully")
        void shouldUpdateAvatarUrlSuccessfully() throws Exception {
            // Given
            UpdateProfileRequest request = new UpdateProfileRequest();
            request.setAvatarUrl("https://example.com/new-avatar.jpg");

            // When
            ResultActions result = mockMvc.perform(patch("/api/me")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)));

            // Then
            result.andDo(print())
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data.avatarUrl").value("https://example.com/new-avatar.jpg"));
        }

        @Test
        @DisplayName("should reject invalid avatar URL")
        void shouldRejectInvalidAvatarUrl() throws Exception {
            // Given
            UpdateProfileRequest request = new UpdateProfileRequest();
            request.setAvatarUrl("not-a-valid-url");

            // When
            ResultActions result = mockMvc.perform(patch("/api/me")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)));

            // Then
            result.andDo(print())
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.success").value(false))
                    .andExpect(jsonPath("$.error.code").value("VALIDATION_ERROR"));
        }

        @Test
        @DisplayName("should reject name that's too long")
        void shouldRejectNameTooLong() throws Exception {
            // Given
            UpdateProfileRequest request = new UpdateProfileRequest();
            request.setName("A".repeat(256)); // Max is 255

            // When
            ResultActions result = mockMvc.perform(patch("/api/me")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)));

            // Then
            result.andDo(print())
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.success").value(false));
        }
    }

    // ============================================
    // GET /api/me/role Tests
    // ============================================
    @Nested
    @DisplayName("GET /api/me/role")
    class GetMyRoleTests {

        @Test
        @DisplayName("should return user role")
        void shouldReturnUserRole() throws Exception {
            // When
            ResultActions result = mockMvc.perform(get("/api/me/role")
                    .contentType(MediaType.APPLICATION_JSON));

            // Then
            result.andDo(print())
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data").value("PUBLIC"));
        }

        @Test
        @DisplayName("should return ADMIN role for admin user")
        void shouldReturnAdminRoleForAdminUser() throws Exception {
            // Given - create admin user
            UserEntity adminUser = UserEntity.builder()
                    .firebaseUid("admin-firebase-uid-" + UUID.randomUUID())
                    .name("Admin User")
                    .phoneE164("+8801700000002")
                    .email("admin@mytree.space")
                    .role(UserRole.ADMIN)
                    .isActive(true)
                    .build();
            adminUser = userRepository.save(adminUser);
            setSecurityContext(adminUser);

            // When
            ResultActions result = mockMvc.perform(get("/api/me/role")
                    .contentType(MediaType.APPLICATION_JSON));

            // Then
            result.andDo(print())
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data").value("ADMIN"));
        }
    }

    // ============================================
    // Response Headers Tests
    // ============================================
    @Nested
    @DisplayName("Response Headers")
    class ResponseHeadersTests {

        @Test
        @DisplayName("should include X-Request-ID in response")
        void shouldIncludeRequestIdInResponse() throws Exception {
            // When
            ResultActions result = mockMvc.perform(get("/api/me")
                    .contentType(MediaType.APPLICATION_JSON));

            // Then
            result.andExpect(header().exists("X-Request-ID"));
        }

        @Test
        @DisplayName("should include security headers in response")
        void shouldIncludeSecurityHeadersInResponse() throws Exception {
            // When
            ResultActions result = mockMvc.perform(get("/api/me")
                    .contentType(MediaType.APPLICATION_JSON));

            // Then
            result.andExpect(header().string("X-Content-Type-Options", "nosniff"))
                    .andExpect(header().string("X-Frame-Options", "DENY"));
        }
    }
}
