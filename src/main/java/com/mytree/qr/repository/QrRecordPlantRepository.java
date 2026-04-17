package com.mytree.qr.repository;

import com.mytree.qr.entity.PlantCategory;
import com.mytree.qr.entity.QrRecordPlantEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for QrRecordPlantEntity operations
 */
@Repository
public interface QrRecordPlantRepository extends JpaRepository<QrRecordPlantEntity, UUID> {

    /**
     * Find plant with photos eagerly loaded
     */
    @Query("SELECT p FROM QrRecordPlantEntity p LEFT JOIN FETCH p.photos WHERE p.id = :id")
    Optional<QrRecordPlantEntity> findByIdWithPhotos(@Param("id") UUID id);

    /**
     * Find all plants by QR record ID
     */
    List<QrRecordPlantEntity> findByQrRecordId(UUID qrRecordId);

    /**
     * Find all plants by QR record ID with photos
     */
    @Query("SELECT DISTINCT p FROM QrRecordPlantEntity p LEFT JOIN FETCH p.photos WHERE p.qrRecord.id = :qrRecordId")
    List<QrRecordPlantEntity> findByQrRecordIdWithPhotos(@Param("qrRecordId") UUID qrRecordId);

    /**
     * Find plants by category
     */
    Page<QrRecordPlantEntity> findByCategory(PlantCategory category, Pageable pageable);

    /**
     * Find unplanted plants by QR record ID
     */
    List<QrRecordPlantEntity> findByQrRecordIdAndIsPlantedFalse(UUID qrRecordId);

    /**
     * Count plants by QR record ID
     */
    long countByQrRecordId(UUID qrRecordId);

    /**
     * Count planted plants by QR record ID
     */
    long countByQrRecordIdAndIsPlantedTrue(UUID qrRecordId);

    /**
     * Check if all plants in a QR record are planted
     */
    @Query("SELECT CASE WHEN COUNT(p) = 0 THEN true ELSE false END FROM QrRecordPlantEntity p WHERE p.qrRecord.id = :qrRecordId AND p.isPlanted = false")
    boolean areAllPlantsPlanted(@Param("qrRecordId") UUID qrRecordId);
}
