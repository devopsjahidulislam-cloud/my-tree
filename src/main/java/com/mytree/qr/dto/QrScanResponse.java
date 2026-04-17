package com.mytree.qr.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Response DTO for public QR scan endpoint
 * 
 * Contains information displayed when someone scans a QR code
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QrScanResponse {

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
     * Batch name (only for BATCH type)
     */
    private String batchName;

    /**
     * Single plant info (for SINGLE type)
     */
    private PlantScanInfo plant;

    /**
     * Multiple plants info (for BATCH type)
     */
    private List<PlantScanInfo> plants;

    /**
     * Plant information for scanning
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PlantScanInfo {
        private UUID id;
        private String name;
        private String category;
        private String size;
        private Boolean isPlanted;
        private Instant plantedAt;
        private List<PhotoScanInfo> referencePhotos;
    }

    /**
     * Photo information for scanning
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PhotoScanInfo {
        private String url;
        private String thumbnailUrl;
    }
}
