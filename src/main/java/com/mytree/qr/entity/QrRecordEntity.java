package com.mytree.qr.entity;

import com.mytree.users.entity.UserEntity;
import com.mytree.vendors.entity.VendorEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * QR Record entity - represents a QR code for tree planting
 * 
 * Can be SINGLE (one plant) or BATCH (multiple plants per QR)
 */
@Entity
@Table(name = "qr_records", indexes = {
        @Index(name = "idx_qr_records_vendor_id", columnList = "vendor_id"),
        @Index(name = "idx_qr_records_created_by_user_id", columnList = "created_by_user_id"),
        @Index(name = "idx_qr_records_type", columnList = "type"),
        @Index(name = "idx_qr_records_status", columnList = "status"),
        @Index(name = "idx_qr_records_created_at", columnList = "created_at")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QrRecordEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    /**
     * QR record type: SINGLE or BATCH
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private QrRecordType type;

    /**
     * Vendor who created this QR (optional)
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vendor_id")
    private VendorEntity vendor;

    /**
     * User who created this QR (for non-vendor users like admin)
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by_user_id")
    private UserEntity createdByUser;

    /**
     * Batch name (only for BATCH type)
     */
    @Column(name = "batch_name", length = 255)
    private String batchName;

    /**
     * QR record status
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private QrRecordStatus status = QrRecordStatus.ACTIVE;

    /**
     * QR code URL (mytree.space/scan?recordId=uuid)
     */
    @Column(name = "qr_url", length = 512)
    private String qrUrl;

    /**
     * QR code PNG image URL
     */
    @Column(name = "qr_png_url", length = 512)
    private String qrPngUrl;

    /**
     * Plants in this QR record
     */
    @OneToMany(mappedBy = "qrRecord", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<QrRecordPlantEntity> plants = new ArrayList<>();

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
     * Add a plant to this QR record
     */
    public void addPlant(QrRecordPlantEntity plant) {
        plants.add(plant);
        plant.setQrRecord(this);
    }

    /**
     * Remove a plant from this QR record
     */
    public void removePlant(QrRecordPlantEntity plant) {
        plants.remove(plant);
        plant.setQrRecord(null);
    }

    /**
     * Get the number of plants in this QR record
     */
    public int getPlantCount() {
        return plants != null ? plants.size() : 0;
    }

    /**
     * Check if all plants have been planted
     */
    public boolean isFullyPlanted() {
        return plants != null && !plants.isEmpty() && 
               plants.stream().allMatch(QrRecordPlantEntity::getIsPlanted);
    }
}
