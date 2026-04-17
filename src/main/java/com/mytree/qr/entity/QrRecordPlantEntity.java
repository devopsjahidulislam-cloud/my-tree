package com.mytree.qr.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * QR Record Plant entity - represents a single plant item within a QR record
 * 
 * For SINGLE type QR records, there will be exactly one plant.
 * For BATCH type QR records, there can be multiple plants.
 */
@Entity
@Table(name = "qr_record_plants", indexes = {
        @Index(name = "idx_qr_record_plants_qr_record_id", columnList = "qr_record_id"),
        @Index(name = "idx_qr_record_plants_category", columnList = "category"),
        @Index(name = "idx_qr_record_plants_is_planted", columnList = "is_planted")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QrRecordPlantEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    /**
     * Parent QR record
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "qr_record_id", nullable = false)
    private QrRecordEntity qrRecord;

    /**
     * Plant name (e.g., "Mango Tree", "Neem Tree")
     */
    @Column(name = "plant_name", nullable = false, length = 255)
    private String plantName;

    /**
     * Plant category
     */
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private PlantCategory category;

    /**
     * Plant size
     */
    @Enumerated(EnumType.STRING)
    @Column(length = 10)
    private PlantSize size;

    /**
     * Additional description or notes
     */
    @Column(columnDefinition = "TEXT")
    private String description;

    /**
     * Whether this plant has been planted
     */
    @Column(name = "is_planted", nullable = false)
    @Builder.Default
    private Boolean isPlanted = false;

    /**
     * When this plant was planted
     */
    @Column(name = "planted_at")
    private Instant plantedAt;

    /**
     * Reference photos from vendor
     */
    @OneToMany(mappedBy = "qrRecordPlant", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<VendorPhotoEntity> photos = new ArrayList<>();

    /**
     * Creation timestamp
     */
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    /**
     * Last update timestamp
     */
    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    /**
     * Add a photo to this plant
     */
    public void addPhoto(VendorPhotoEntity photo) {
        photos.add(photo);
        photo.setQrRecordPlant(this);
    }

    /**
     * Remove a photo from this plant
     */
    public void removePhoto(VendorPhotoEntity photo) {
        photos.remove(photo);
        photo.setQrRecordPlant(null);
    }

    /**
     * Mark this plant as planted
     */
    public void markAsPlanted() {
        this.isPlanted = true;
        this.plantedAt = Instant.now();
    }
}
