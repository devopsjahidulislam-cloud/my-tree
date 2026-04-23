package com.mytree.planting.controller;

import com.mytree.auth.annotation.CurrentUser;
import com.mytree.common.api.ApiResponse;
import com.mytree.common.exception.UnauthorizedException;
import com.mytree.common.ratelimit.RateLimit;
import com.mytree.planting.dto.SubmitPlantingRequest;
import com.mytree.planting.dto.TreePlantingResponse;
import com.mytree.planting.entity.TreePlantingEntity;
import com.mytree.planting.entity.VerificationStatus;
import com.mytree.planting.service.TreePlantingService;
import com.mytree.users.entity.UserEntity;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * Tree Planting Controller
 * 
 * Endpoints for submitting and viewing tree plantings.
 * - Submit planting (FIELD_WORKER, VENDOR roles)
 * - View planting profile (public with privacy)
 * - View my plantings (authenticated)
 */
@Slf4j
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Tag(name = "Tree Plantings", description = "Endpoints for submitting and viewing tree plantings")
public class TreePlantingController {

    private final TreePlantingService treePlantingService;

    // =========================================================
    // PLANTING SUBMISSION ENDPOINTS
    // =========================================================

    /**
     * POST /api/plantings - Submit a tree planting
     */
    @PostMapping("/plantings")
    @PreAuthorize("hasAnyRole('FIELD_WORKER', 'VENDOR', 'ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @RateLimit(requests = 20, durationSeconds = 60)
    @Operation(
            summary = "Submit tree planting",
            description = "Submit a new tree planting record. Requires FIELD_WORKER, VENDOR, or ADMIN role."
    )
    public ResponseEntity<ApiResponse<TreePlantingResponse>> submitPlanting(
            @Valid @RequestBody SubmitPlantingRequest request,
            @CurrentUser UserEntity currentUser
    ) {
        log.info("🌱 Submit planting request from user: {}", currentUser.getId());

        TreePlantingResponse response = treePlantingService.submitPlanting(request, currentUser);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response));
    }

    // =========================================================
    // PLANTING VIEW ENDPOINTS
    // =========================================================

    /**
     * GET /api/plantings/{id} - Get tree planting profile
     * 
     * Public endpoint with privacy rules:
     * - Not logged in: approximate location, no planter info
     * - Logged in (verified tree): exact location, planter name
     * - Owner: exact location, full planter info
     */
    @GetMapping("/plantings/{id}")
    @RateLimit(requests = 200, durationSeconds = 60)
    @Operation(
            summary = "Get tree planting profile",
            description = "Get tree planting details. Privacy rules apply - public sees approximate location."
    )
    public ResponseEntity<ApiResponse<TreePlantingResponse>> getPlanting(
            @Parameter(description = "Tree planting ID") @PathVariable UUID id,
            @CurrentUser(required = false) UserEntity currentUser
    ) {
        log.info("🌳 Get planting profile: {} by user: {}", id, currentUser != null ? currentUser.getId() : "anonymous");

        TreePlantingResponse response = treePlantingService.getPlantingById(id, currentUser);

        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * GET /api/plantings/my - Get my planted trees
     */
    @GetMapping("/plantings/my")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(
            summary = "Get my planted trees",
            description = "Get paginated list of trees planted by the current user"
    )
    public ResponseEntity<ApiResponse<Page<TreePlantingResponse>>> getMyPlantings(
            @CurrentUser UserEntity currentUser,
            @PageableDefault(size = 20) Pageable pageable,
            @Parameter(description = "Filter by status") @RequestParam(required = false) String status
    ) {
        log.info("📋 Get my plantings for user: {}", currentUser.getId());

        VerificationStatus filterStatus = null;
        if (status != null && !status.equals("ALL")) {
            try {
                filterStatus = VerificationStatus.valueOf(status.toUpperCase());
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("Invalid status: " + status + ". Valid values: PENDING, VERIFIED, FLAGGED, REJECTED, ALL");
            }
        }

        Page<TreePlantingResponse> plantings = treePlantingService.getMyPlantings(currentUser, pageable, filterStatus);

        return ResponseEntity.ok(ApiResponse.success(plantings));
    }

    // =========================================================
    // ADMIN VERIFICATION ENDPOINTS (M5)
    // =========================================================

    /**
     * POST /api/admin/verifications/{id}/approve - Approve flagged planting
     */
    @PostMapping("/admin/verifications/{id}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(
            summary = "Approve flagged planting",
            description = "Approve a flagged planting after manual review. ADMIN only."
    )
    public ResponseEntity<ApiResponse<TreePlantingResponse>> approvePlanting(
            @Parameter(description = "Tree planting ID") @PathVariable UUID id,
            @CurrentUser UserEntity admin,
            @RequestBody(required = false) ApproveRejectRequest request
    ) {
        log.info("✅ Admin approve planting: {} by admin: {}", id, admin.getId());

        String notes = request != null ? request.getNotes() : null;
        TreePlantingResponse response = treePlantingService.approvePlanting(id, admin, notes);

        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * POST /api/admin/verifications/{id}/reject - Reject flagged planting
     */
    @PostMapping("/admin/verifications/{id}/reject")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(
            summary = "Reject flagged planting",
            description = "Reject a flagged planting after manual review. ADMIN only."
    )
    public ResponseEntity<ApiResponse<TreePlantingResponse>> rejectPlanting(
            @Parameter(description = "Tree planting ID") @PathVariable UUID id,
            @CurrentUser UserEntity admin,
            @RequestBody(required = false) ApproveRejectRequest request
    ) {
        log.info("❌ Admin reject planting: {} by admin: {}", id, admin.getId());

        String notes = request != null ? request.getNotes() : null;
        TreePlantingResponse response = treePlantingService.rejectPlanting(id, admin, notes);

        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * GET /api/admin/verifications/flagged - Get flagged plantings
     */
    @GetMapping("/admin/verifications/flagged")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(
            summary = "Get flagged plantings",
            description = "Get flagged plantings for manual review. ADMIN only."
    )
    public ResponseEntity<ApiResponse<Page<TreePlantingEntity>>> getFlaggedPlantings(
            @PageableDefault(size = 20) Pageable pageable
    ) {
        log.info("📋 Get flagged plantings for admin review");

        Page<TreePlantingEntity> flagged = treePlantingService.getFlaggedPlantings(pageable);

        return ResponseEntity.ok(ApiResponse.success(flagged));
    }

    /**
     * Request body for approve/reject endpoints
     */
    public static class ApproveRejectRequest {
        private String notes;

        public String getNotes() {
            return notes;
        }

        public void setNotes(String notes) {
            this.notes = notes;
        }
    }
}