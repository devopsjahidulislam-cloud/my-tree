package com.mytree.qr.repository;

import com.mytree.qr.entity.VendorPhotoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Repository for VendorPhotoEntity operations
 */
@Repository
public interface VendorPhotoRepository extends JpaRepository<VendorPhotoEntity, UUID> {

    /**
     * Find all photos by QR record plant ID (ordered by display order)
     */
    List<VendorPhotoEntity> findByQrRecordPlantIdOrderByDisplayOrderAsc(UUID qrRecordPlantId);

    /**
     * Count photos by QR record plant ID
     */
    long countByQrRecordPlantId(UUID qrRecordPlantId);

    /**
     * Get max display order for a plant
     */
    @Query("SELECT COALESCE(MAX(p.displayOrder), -1) FROM VendorPhotoEntity p WHERE p.qrRecordPlant.id = :plantId")
    int getMaxDisplayOrder(@Param("plantId") UUID plantId);

    /**
     * Delete all photos for a plant
     */
    void deleteByQrRecordPlantId(UUID qrRecordPlantId);
}
