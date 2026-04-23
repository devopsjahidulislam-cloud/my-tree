package com.mytree.planting.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Request DTO for submitting a tree planting
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubmitPlantingRequest {

    /**
     * QR Record ID (which QR was scanned)
     */
    @NotNull(message = "QR record ID is required")
    private UUID qrRecordId;

    /**
     * QR Record Plant ID (for BATCH type QRs)
     */
    private UUID qrRecordPlantId;

    /**
     * GPS Latitude (Bangladesh bounds: 20.5-26.6)
     */
    @NotNull(message = "Latitude is required")
    @DecimalMin(value = "20.5", message = "Latitude must be within Bangladesh bounds (20.5-26.6)")
    @DecimalMax(value = "26.6", message = "Latitude must be within Bangladesh bounds (20.5-26.6)")
    private BigDecimal lat;

    /**
     * GPS Longitude (Bangladesh bounds: 88.0-92.7)
     */
    @NotNull(message = "Longitude is required")
    @DecimalMin(value = "88.0", message = "Longitude must be within Bangladesh bounds (88.0-92.7)")
    @DecimalMax(value = "92.7", message = "Longitude must be within Bangladesh bounds (88.0-92.7)")
    private BigDecimal lng;

    /**
     * When was it planted (cannot be future date)
     */
    @NotNull(message = "Planted date is required")
    @PastOrPresent(message = "Planted date cannot be in the future")
    private Instant plantedAt;

    /**
     * Photo URLs (1-10 URLs)
     */
    @NotNull(message = "At least one photo is required")
    @Size(min = 1, max = 10, message = "Photo count must be between 1 and 10")
    private List<String> photos;

    /**
     * Idempotency key (client-generated UUID)
     */
    @NotNull(message = "Request ID is required for idempotency")
    private String requestId;

    /**
     * Optional notes from planter
     */
    @Size(max = 500, message = "Notes must be 500 characters or less")
    private String notes;
}