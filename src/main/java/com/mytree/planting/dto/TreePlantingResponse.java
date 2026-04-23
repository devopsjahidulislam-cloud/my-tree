package com.mytree.planting.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Response DTO for tree planting
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TreePlantingResponse {

    /**
     * Tree planting ID
     */
    private UUID treePlantingId;

    /**
     * Plant information
     */
    private PlantInfo plant;

    /**
     * Location information
     */
    private LocationInfo location;

    /**
     * Verification status
     */
    private String verificationStatus;

    /**
     * When it was planted
     */
    private Instant plantedAt;

    /**
     * Photo URLs
     */
    private List<String> photos;

    /**
     * AI verification details (null if pending)
     */
    private AiVerificationInfo aiVerification;

    /**
     * Planter information (only for owner/verified trees)
     */
    private PlanterInfo planter;

    /**
     * Map URL for sharing
     */
    private String mapUrl;

    /**
     * Success message
     */
    private String message;

    /**
     * When submitted
     */
    private Instant submittedAt;

    /**
     * Plant information
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PlantInfo {
        private String name;
        private String category;
        private String size;
    }

    /**
     * Location information
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LocationInfo {
        private BigDecimal lat;
        private BigDecimal lng;
        private String district;
        private Boolean approximate;
    }

    /**
     * AI verification details
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AiVerificationInfo {
        private BigDecimal similarityScore;
        private String justification;
        private String model;
        private Instant verifiedAt;
    }

    /**
     * Planter information
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PlanterInfo {
        private UUID id;
        private String name;
        private String phoneE164; // Only for owner
    }
}