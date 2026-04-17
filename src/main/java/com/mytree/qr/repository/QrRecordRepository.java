package com.mytree.qr.repository;

import com.mytree.qr.entity.QrRecordEntity;
import com.mytree.qr.entity.QrRecordStatus;
import com.mytree.qr.entity.QrRecordType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Repository for QrRecordEntity operations
 */
@Repository
public interface QrRecordRepository extends JpaRepository<QrRecordEntity, UUID> {

    /**
     * Find QR record with plants eagerly loaded
     */
    @Query("SELECT q FROM QrRecordEntity q LEFT JOIN FETCH q.plants WHERE q.id = :id")
    Optional<QrRecordEntity> findByIdWithPlants(@Param("id") UUID id);

    /**
     * Find QR records by vendor ID
     */
    Page<QrRecordEntity> findByVendorId(UUID vendorId, Pageable pageable);

    /**
     * Find QR records by created user ID
     */
    Page<QrRecordEntity> findByCreatedByUserId(UUID userId, Pageable pageable);

    /**
     * Find QR records by type
     */
    Page<QrRecordEntity> findByType(QrRecordType type, Pageable pageable);

    /**
     * Find QR records by status
     */
    Page<QrRecordEntity> findByStatus(QrRecordStatus status, Pageable pageable);

    /**
     * Find active QR records by vendor ID
     */
    Page<QrRecordEntity> findByVendorIdAndStatus(UUID vendorId, QrRecordStatus status, Pageable pageable);

    /**
     * Count QR records by vendor ID
     */
    long countByVendorId(UUID vendorId);

    /**
     * Count QR records by vendor ID and status
     */
    long countByVendorIdAndStatus(UUID vendorId, QrRecordStatus status);

    /**
     * Find QR records by vendor and type
     */
    @Query("SELECT q FROM QrRecordEntity q WHERE q.vendor.id = :vendorId AND q.type = :type")
    Page<QrRecordEntity> findByVendorIdAndType(@Param("vendorId") UUID vendorId, 
                                                @Param("type") QrRecordType type, 
                                                Pageable pageable);
}
