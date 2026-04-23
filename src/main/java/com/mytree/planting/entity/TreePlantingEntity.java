package com.mytree.planting.entity;

import com.mytree.qr.entity.QrRecordEntity;
import com.mytree.qr.entity.QrRecordPlantEntity;
import com.mytree.users.entity.UserEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Tree Planting entity - represents a planted tree record
 * 
 * Created when a field worker scans a QR code and submits planting data
 * with GPS coordinates and photos.
 */
@Entity
@Table(name = "tree_plantings", indexes = {
        @Index(name = "idx_plantings_qr_record_id", columnList = "qr_record_id"),
        @Index(name = "idx_plantings_planted_by_user_id", columnList = "planted_by_user_id"),
        @Index(name = "idx_plantings_verification_status", columnList = "verification_status"),
        @Index(name = "idx_plantings_planted_at", columnList = "planted_at"),
        @Index(name = "idx_plantings_request_id", columnList = "request_id", unique = true),
        @Index(name = "idx_plantings_latitude", columnList = "latitude"),
        @Index(name = "idx_plantings_longitude", columnList = "longitude")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TreePlantingEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    /**
     * Link to QR record (which QR was scanned)
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "qr_record_id", nullable = false)
    private QrRecordEntity qrRecord;

    /**
     * Link to specific plant in the QR (for BATCH type QRs)
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "qr_record_plant_id")
    private QrRecordPlantEntity qrRecordPlant;

    /**
     * Who planted this tree
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "planted_by_user_id", nullable = false)
    private UserEntity plantedByUser;

    /**
     * GPS Latitude (Bangladesh bounds: 20.5-26.6)
     */
    @Column(name = "latitude", nullable = false, precision = 10, scale = 8)
    private BigDecimal latitude;

    /**
     * GPS Longitude (Bangladesh bounds: 88.0-92.7)
     */
    @Column(name = "longitude", nullable = false, precision = 11, scale = 8)
    private BigDecimal longitude;

    /**
     * When was it planted
     */
    @Column(name = "planted_at", nullable = false)
    private Instant plantedAt;

    /**
     * Photo URLs (stored as JSON array)
     */
    @Column(name = "photo_urls", columnDefinition = "jsonb", nullable = false)
    @Convert(converter = StringListConverter.class)
    private List<String> photoUrls;

    /**
     * AI Verification status
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "verification_status", nullable = false, length = 20)
    @Builder.Default
    private VerificationStatus verificationStatus = VerificationStatus.PENDING;

    /**
     * AI similarity score (0-100)
     */
    @Column(name = "ai_similarity_score", precision = 5, scale = 2)
    private BigDecimal aiSimilarityScore;

    /**
     * AI justification text
     */
    @Column(name = "ai_justification", columnDefinition = "TEXT")
    private String aiJustification;

    /**
     * AI model used for verification
     */
    @Column(name = "ai_model", length = 50)
    private String aiModel;

    /**
     * When AI verified
     */
    @Column(name = "ai_verified_at")
    private Instant aiVerifiedAt;

    /**
     * Admin who reviewed
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reviewed_by_user_id")
    private UserEntity reviewedByUser;

    /**
     * When admin reviewed
     */
    @Column(name = "reviewed_at")
    private Instant reviewedAt;

    /**
     * Admin review notes
     */
    @Column(name = "review_notes", columnDefinition = "TEXT")
    private String reviewNotes;

    /**
     * Optional notes from planter
     */
    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    /**
     * Idempotency key (prevents duplicate submissions)
     */
    @Column(name = "request_id", nullable = false, unique = true, length = 255)
    private String requestId;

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
     * Check if this planting is verified
     */
    public boolean isVerified() {
        return verificationStatus == VerificationStatus.VERIFIED;
    }

    /**
     * Check if this planting is flagged
     */
    public boolean isFlagged() {
        return verificationStatus == VerificationStatus.FLAGGED;
    }

    /**
     * Check if this planting is pending
     */
    public boolean isPending() {
        return verificationStatus == VerificationStatus.PENDING;
    }

    /**
     * Check if this planting is rejected
     */
    public boolean isRejected() {
        return verificationStatus == VerificationStatus.REJECTED;
    }
}