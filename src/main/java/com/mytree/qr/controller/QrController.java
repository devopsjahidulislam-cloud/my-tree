package com.mytree.qr.controller;

import com.mytree.auth.annotation.CurrentUser;
import com.mytree.common.api.ApiResponse;
import com.mytree.common.ratelimit.RateLimit;
import com.mytree.qr.dto.*;
import com.mytree.qr.service.QrPngService;
import com.mytree.qr.service.QrService;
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
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.UUID;

/**
 * QR Code Controller
 * 
 * Endpoints for creating and managing QR codes.
 * - Vendors can create single and batch QR codes
 * - Public users can scan QR codes to get plant info
 */
@Slf4j
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Tag(name = "QR Codes", description = "Endpoints for QR code generation and scanning")
public class QrController {

    private final QrService qrService;
    private final QrPngService qrPngService;

    // =========================================================
    // VENDOR ENDPOINTS (Requires VENDOR or ADMIN role)
    // =========================================================

    /**
     * POST /api/vendor/qr/single - Create a single QR code
     */
    @PostMapping("/vendor/qr/single")
    @PreAuthorize("hasAnyRole('VENDOR', 'ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @RateLimit(requests = 100, durationSeconds = 60)
    @Operation(
            summary = "Create single QR code",
            description = "Creates a QR code for a single plant. Requires VENDOR or ADMIN role."
    )
    public ResponseEntity<ApiResponse<QrRecordResponse>> createSingleQr(
            @Valid @RequestBody CreateSingleQrRequest request,
            @CurrentUser UserEntity currentUser
    ) {
        log.info("📱 Create single QR request from user: {}", currentUser.getId());

        QrRecordResponse response = qrService.createSingleQr(request, currentUser);

        log.info("✅ Created single QR: {} for plant: {}", response.getRecordId(), request.getPlantName());

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response));
    }

    /**
     * POST /api/vendor/qr/batch - Create a batch QR code
     */
    @PostMapping("/vendor/qr/batch")
    @PreAuthorize("hasAnyRole('VENDOR', 'ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @RateLimit(requests = 50, durationSeconds = 60)
    @Operation(
            summary = "Create batch QR code",
            description = "Creates a QR code for multiple plants. Requires VENDOR or ADMIN role."
    )
    public ResponseEntity<ApiResponse<QrRecordResponse>> createBatchQr(
            @Valid @RequestBody CreateBatchQrRequest request,
            @CurrentUser UserEntity currentUser
    ) {
        log.info("📱 Create batch QR request from user: {}, batch: {}, plants: {}", 
                currentUser.getId(), request.getBatchName(), request.getPlants().size());

        QrRecordResponse response = qrService.createBatchQr(request, currentUser);

        log.info("✅ Created batch QR: {} with {} plants", response.getRecordId(), response.getPlantCount());

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response));
    }

    /**
     * GET /api/vendor/qr/my - Get my QR records
     */
    @GetMapping("/vendor/qr/my")
    @PreAuthorize("hasAnyRole('VENDOR', 'ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(
            summary = "Get my QR codes",
            description = "Returns paginated list of QR codes created by the current user"
    )
    public ResponseEntity<ApiResponse<Page<QrRecordResponse>>> getMyQrRecords(
            @CurrentUser UserEntity currentUser,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        log.info("📋 Get my QR records for user: {}", currentUser.getId());

        Page<QrRecordResponse> records = qrService.getQrRecordsByUser(currentUser.getId(), pageable);

        return ResponseEntity.ok(ApiResponse.success(records));
    }

    /**
     * DELETE /api/vendor/qr/{recordId} - Deactivate a QR record
     */
    @DeleteMapping("/vendor/qr/{recordId}")
    @PreAuthorize("hasAnyRole('VENDOR', 'ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(
            summary = "Deactivate QR code",
            description = "Deactivates a QR code. Only the owner can deactivate their QR codes."
    )
    public ResponseEntity<ApiResponse<Void>> deactivateQrRecord(
            @Parameter(description = "QR Record ID") @PathVariable UUID recordId,
            @CurrentUser UserEntity currentUser
    ) {
        log.info("🗑️ Deactivate QR request for record: {} by user: {}", recordId, currentUser.getId());

        qrService.deactivateQrRecord(recordId, currentUser);

        log.info("✅ Deactivated QR record: {}", recordId);

        return ResponseEntity.ok(ApiResponse.success());
    }

    // =========================================================
    // PUBLIC ENDPOINTS (No authentication required)
    // =========================================================

    /**
     * GET /api/qr/{recordId} - Get QR record info (for scanning)
     * 
     * Public endpoint - no authentication required
     */
    @GetMapping("/qr/{recordId}")
    @RateLimit(requests = 200, durationSeconds = 60)
    @Operation(
            summary = "Get QR code info (Public)",
            description = "Returns QR code information when scanned. No authentication required."
    )
    public ResponseEntity<ApiResponse<QrScanResponse>> getQrRecordForScan(
            @Parameter(description = "QR Record ID") @PathVariable UUID recordId
    ) {
        log.info("🔍 QR scan request for record: {}", recordId);

        QrScanResponse response = qrService.getQrRecordForScan(recordId);

        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * GET /api/qr/{recordId}/png - Get QR code as PNG image
     * 
     * Public endpoint - returns QR code image for download
     */
    @GetMapping(value = "/qr/{recordId}/png", produces = MediaType.IMAGE_PNG_VALUE)
    @RateLimit(requests = 100, durationSeconds = 60)
    @Operation(
            summary = "Get QR code image",
            description = "Returns the QR code as a PNG image for download or display."
    )
    public ResponseEntity<byte[]> getQrPngImage(
            @Parameter(description = "QR Record ID") @PathVariable UUID recordId,
            @Parameter(description = "Image size in pixels") @RequestParam(defaultValue = "300") int size
    ) throws IOException {
        log.info("🖼️ QR PNG request for record: {}, size: {}x{}", recordId, size, size);

        // Validate record exists
        qrService.getQrRecordForScan(recordId);

        // Generate QR PNG
        String qrUrl = qrPngService.generateQrUrl(recordId);
        byte[] pngData = qrPngService.generateQrPng(qrUrl, size, size);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.IMAGE_PNG);
        headers.setContentLength(pngData.length);
        headers.setContentDispositionFormData("attachment", "qr-" + recordId + ".png");

        return new ResponseEntity<>(pngData, headers, HttpStatus.OK);
    }

    // =========================================================
    // AUTHENTICATED ENDPOINTS (Any authenticated user)
    // =========================================================

    /**
     * GET /api/qr/{recordId}/details - Get QR record details (authenticated)
     */
    @GetMapping("/qr/{recordId}/details")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(
            summary = "Get QR code details (Authenticated)",
            description = "Returns detailed QR code information. Requires authentication."
    )
    public ResponseEntity<ApiResponse<QrRecordResponse>> getQrRecordDetails(
            @Parameter(description = "QR Record ID") @PathVariable UUID recordId,
            @CurrentUser UserEntity currentUser
    ) {
        log.info("📋 QR details request for record: {} by user: {}", recordId, currentUser.getId());

        QrRecordResponse response = qrService.getQrRecord(recordId);

        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
