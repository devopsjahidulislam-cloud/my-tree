package com.mytree.qr.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.UUID;

/**
 * Vendor Photo entity - reference photos uploaded by vendors
 * 
 * These photos are used for AI verification when comparing
 * against planting submission photos.
 */
@Entity
@Table(name = "vendor_photos", indexes = {
        @Index(name = "idx_vendor_photos_qr_record_plant_id", columnList = "qr_record_plant_id"),
        @Index(name = "idx_vendor_photos_display_order", columnList = "display_order")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VendorPhotoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    /**
     * Parent QR record plant
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "qr_record_plant_id", nullable = false)
    private QrRecordPlantEntity qrRecordPlant;

    /**
     * Photo URL (full resolution)
     */
    @Column(nullable = false, length = 512)
    private String url;

    /**
     * Thumbnail URL (for preview)
     */
    @Column(name = "thumbnail_url", length = 512)
    private String thumbnailUrl;

    /**
     * Original file name
     */
    @Column(name = "file_name", length = 255)
    private String fileName;

    /**
     * File size in bytes
     */
    @Column(name = "file_size")
    private Long fileSize;

    /**
     * Content type (e.g., image/jpeg)
     */
    @Column(name = "content_type", length = 100)
    private String contentType;

    /**
     * Display order for multiple photos
     */
    @Column(name = "display_order", nullable = false)
    @Builder.Default
    private Integer displayOrder = 0;

    /**
     * Creation timestamp
     */
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
}
