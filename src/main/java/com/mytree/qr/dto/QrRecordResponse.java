package com.mytree.qr.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Response DTO for QR record creation and retrieval
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QrRecordResponse {

    /**
     * QR Record ID
     */
    private UUID recordId;

    /**
     * QR record type (SINGLE or BATCH)
     */
    private String type;

    /**
     * QR record status
     */
    private String status;

    /**
     * QR URL (mytree.space/scan?recordId=uuid)
     */
    private String qrUrl;

    /**
     * QR PNG image URL
     */
    private String qrPngUrl;

    /**
     * Batch name (only for BATCH type)
     */
    private String batchName;

    /**
     * Number of plants in this QR record
     */
    private Integer plantCount;

    /**
     * Single plant info (for SINGLE type)
     */
    private PlantInfo plant;

    /**
     * Multiple plants info (for BATCH type)
     */
    private List<PlantInfo> plants;

    /**
     * Creation timestamp
     */
    private Instant createdAt;

    /**
     * Plant information
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PlantInfo {
        private UUID id;
        private String name;
        private String category;
        private String size;
        private String description;
        private Boolean isPlanted;
        private List<PhotoInfo> referencePhotos;
    }

    /**
     * Photo information
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PhotoInfo {
        private UUID id;
        private String url;
        private String thumbnailUrl;
    }
}
