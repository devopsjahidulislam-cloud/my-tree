package com.mytree.vendors.entity;

import com.mytree.users.entity.UserEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.UUID;

/**
 * Vendor entity representing plant vendors/nurseries
 * 
 * Vendors create QR codes and upload reference photos for plants.
 */
@Entity
@Table(name = "vendors", indexes = {
        @Index(name = "idx_vendors_user_id", columnList = "user_id"),
        @Index(name = "idx_vendors_name", columnList = "name"),
        @Index(name = "idx_vendors_is_active", columnList = "is_active")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VendorEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    /**
     * Vendor/Nursery name
     */
    @Column(nullable = false, length = 255)
    private String name;

    /**
     * Contact person name
     */
    @Column(name = "contact_name", length = 255)
    private String contactName;

    /**
     * Contact phone number
     */
    @Column(name = "contact_phone", length = 20)
    private String contactPhone;

    /**
     * Contact email address
     */
    @Column(name = "contact_email", length = 255)
    private String contactEmail;

    /**
     * Vendor address
     */
    @Column(columnDefinition = "TEXT")
    private String address;

    /**
     * Linked user account (optional)
     * Allows a user to be associated with a vendor
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private UserEntity user;

    /**
     * Whether this vendor is active
     */
    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;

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
     * User ID who created this vendor
     */
    @Column(name = "created_by", length = 128)
    private String createdBy;

    /**
     * User ID who last updated this vendor
     */
    @Column(name = "updated_by", length = 128)
    private String updatedBy;
}
