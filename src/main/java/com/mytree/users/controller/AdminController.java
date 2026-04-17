package com.mytree.users.controller;

import com.mytree.auth.annotation.CurrentUser;
import com.mytree.common.api.ApiResponse;
import com.mytree.users.dto.UserResponse;
import com.mytree.users.entity.UserEntity;
import com.mytree.users.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * Admin Controller
 * 
 * Admin-only endpoints for user management.
 */
@Slf4j
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin", description = "Admin-only endpoints for user management")
@SecurityRequirement(name = "bearerAuth")
public class AdminController {

    private final UserService userService;

    /**
     * PATCH /api/admin/users/{userId}/role - Assign role to user
     */
    @PatchMapping("/users/{userId}/role")
    @Operation(
            summary = "Assign role to user",
            description = "Assign VENDOR, FIELD_WORKER, or PUBLIC role to a user. Cannot assign ADMIN role."
    )
    public ResponseEntity<ApiResponse<UserResponse>> assignUserRole(
            @PathVariable UUID userId,
            @RequestParam String role,
            @CurrentUser UserEntity currentUser
    ) {
        log.info("Admin {} assigning role {} to user {}", currentUser.getId(), role, userId);
        UserResponse response = userService.assignRole(userId, role);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * GET /api/admin/users/{userId} - Get user by ID
     */
    @GetMapping("/users/{userId}")
    @Operation(
            summary = "Get user by ID",
            description = "Admin endpoint to view any user's details"
    )
    public ResponseEntity<ApiResponse<UserResponse>> getUserById(
            @PathVariable UUID userId
    ) {
        UserResponse response = userService.getUserById(userId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
