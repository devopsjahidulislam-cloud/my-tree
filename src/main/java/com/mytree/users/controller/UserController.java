package com.mytree.users.controller;

import com.mytree.auth.annotation.CurrentUser;
import com.mytree.common.api.ApiResponse;
import com.mytree.users.dto.UpdateProfileRequest;
import com.mytree.users.dto.UserProfileResponse;
import com.mytree.users.entity.UserEntity;
import com.mytree.users.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * User Profile Controller
 * 
 * Endpoints for authenticated user to view and update their profile.
 */
@Slf4j
@RestController
@RequestMapping("/api/me")
@RequiredArgsConstructor
@Tag(name = "User Profile", description = "Endpoints for managing user profile")
@SecurityRequirement(name = "bearerAuth")
public class UserController {

    private final UserService userService;

    /**
     * GET /api/me - Get current user's profile
     */
    @GetMapping
    @Operation(
            summary = "Get my profile",
            description = "Returns the authenticated user's profile information"
    )
    public ResponseEntity<ApiResponse<UserProfileResponse>> getMyProfile(
            @CurrentUser UserEntity currentUser
    ) {
        log.info("📋 Get profile request for user: {}", currentUser.getId());

        UserProfileResponse profile = userService.toProfileResponse(currentUser);

        return ResponseEntity.ok(ApiResponse.success(profile));
    }

    /**
     * PATCH /api/me - Update current user's profile
     */
    @PatchMapping
    @Operation(
            summary = "Update my profile",
            description = "Updates the authenticated user's profile (name, avatar)"
    )
    public ResponseEntity<ApiResponse<UserProfileResponse>> updateMyProfile(
            @CurrentUser UserEntity currentUser,
            @Valid @RequestBody UpdateProfileRequest request
    ) {
        log.info("✏️ Update profile request for user: {}", currentUser.getId());

        UserEntity updatedUser = userService.updateProfile(currentUser.getId(), request);
        UserProfileResponse profile = userService.toProfileResponse(updatedUser);

        return ResponseEntity.ok(ApiResponse.success(profile));
    }

    /**
     * GET /api/me/role - Get current user's role
     */
    @GetMapping("/role")
    @Operation(
            summary = "Get my role",
            description = "Returns the authenticated user's role"
    )
    public ResponseEntity<ApiResponse<String>> getMyRole(
            @CurrentUser UserEntity currentUser
    ) {
        return ResponseEntity.ok(ApiResponse.success(currentUser.getRole().name()));
    }
}
