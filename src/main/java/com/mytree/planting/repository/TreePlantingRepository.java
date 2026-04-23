package com.mytree.planting.repository;

import com.mytree.planting.entity.TreePlantingEntity;
import com.mytree.planting.entity.VerificationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for TreePlantingEntity
 */
@Repository
public interface TreePlantingRepository extends JpaRepository<TreePlantingEntity, UUID> {

    /**
     * Find by request ID (for idempotency check)
     */
    Optional<TreePlantingEntity> findByRequestId(String requestId);

    /**
     * Check if request ID exists
     */
    boolean existsByRequestId(String requestId);

    /**
     * Find plantings by user (paginated)
     */
    Page<TreePlantingEntity> findByPlantedByUserId(UUID userId, Pageable pageable);

    /**
     * Find plantings by user and status (paginated)
     */
    Page<TreePlantingEntity> findByPlantedByUserIdAndVerificationStatus(UUID userId, VerificationStatus status, Pageable pageable);

    /**
     * Find plantings by verification status (paginated)
     */
    Page<TreePlantingEntity> findByVerificationStatus(VerificationStatus status, Pageable pageable);

    /**
     * Find flagged plantings for admin review (paginated)
     */
    Page<TreePlantingEntity> findByVerificationStatusOrderByCreatedAtDesc(VerificationStatus status, Pageable pageable);

    /**
     * Find planting by ID with QR record and plant details
     */
    @Query("SELECT tp FROM TreePlantingEntity tp " +
           "JOIN FETCH tp.qrRecord qr " +
           "LEFT JOIN FETCH tp.qrRecordPlant plant " +
           "LEFT JOIN FETCH tp.plantedByUser user " +
           "WHERE tp.id = :id")
    Optional<TreePlantingEntity> findByIdWithDetails(@Param("id") UUID id);

    /**
     * Find planting by ID with all relations for admin
     */
    @Query("SELECT tp FROM TreePlantingEntity tp " +
           "JOIN FETCH tp.qrRecord qr " +
           "LEFT JOIN FETCH tp.qrRecordPlant plant " +
           "LEFT JOIN FETCH tp.plantedByUser user " +
           "LEFT JOIN FETCH tp.reviewedByUser reviewer " +
           "WHERE tp.id = :id")
    Optional<TreePlantingEntity> findByIdWithAllRelations(@Param("id") UUID id);

    /**
     * Find verified trees within a bounding box (for map display)
     */
    @Query("SELECT tp FROM TreePlantingEntity tp " +
           "WHERE tp.verificationStatus = 'VERIFIED' " +
           "AND tp.latitude BETWEEN :minLat AND :maxLat " +
           "AND tp.longitude BETWEEN :minLng AND :maxLng " +
           "ORDER BY tp.plantedAt DESC")
    Page<TreePlantingEntity> findVerifiedTreesInBoundingBox(
            @Param("minLat") BigDecimal minLat,
            @Param("maxLat") BigDecimal maxLat,
            @Param("minLng") BigDecimal minLng,
            @Param("maxLng") BigDecimal maxLng,
            Pageable pageable);

    /**
     * Find verified trees within a bounding box with category filter
     */
    @Query("SELECT tp FROM TreePlantingEntity tp " +
           "JOIN tp.qrRecord qr " +
           "JOIN qr.plants plant " +
           "WHERE tp.verificationStatus = 'VERIFIED' " +
           "AND tp.latitude BETWEEN :minLat AND :maxLat " +
           "AND tp.longitude BETWEEN :minLng AND :maxLng " +
           "AND plant.category = :category " +
           "ORDER BY tp.plantedAt DESC")
    Page<TreePlantingEntity> findVerifiedTreesInBoundingBoxWithCategory(
            @Param("minLat") BigDecimal minLat,
            @Param("maxLat") BigDecimal maxLat,
            @Param("minLng") BigDecimal minLng,
            @Param("maxLng") BigDecimal maxLng,
            @Param("category") String category,
            Pageable pageable);

    /**
     * Count plantings by status
     */
    long countByVerificationStatus(VerificationStatus status);

    /**
     * Get total count of verified trees
     */
    @Query("SELECT COUNT(tp) FROM TreePlantingEntity tp WHERE tp.verificationStatus = 'VERIFIED'")
    long countVerifiedTrees();

    /**
     * Get count of trees planted today
     */
    @Query("SELECT COUNT(tp) FROM TreePlantingEntity tp WHERE tp.createdAt >= CURRENT_DATE")
    long countTreesPlantedToday();

    /**
     * Get count of trees planted this week
     */
    @Query("SELECT COUNT(tp) FROM TreePlantingEntity tp WHERE tp.createdAt >= CURRENT_DATE - 7")
    long countTreesPlantedThisWeek();

    /**
     * Get count of trees planted this month
     */
    @Query("SELECT COUNT(tp) FROM TreePlantingEntity tp WHERE tp.createdAt >= CURRENT_DATE - 30")
    long countTreesPlantedThisMonth();

    /**
     * Get count of trees planted this year
     */
    @Query("SELECT COUNT(tp) FROM TreePlantingEntity tp WHERE tp.createdAt >= CURRENT_DATE - 365")
    long countTreesPlantedThisYear();

    /**
     * Get all verified trees with their coordinates (for district aggregation in service layer)
     */
    @Query("SELECT tp.latitude, tp.longitude FROM TreePlantingEntity tp " +
           "WHERE tp.verificationStatus = 'VERIFIED'")
    List<Object[]> getVerifiedTreeCoordinates();

    /**
     * Get category-wise tree counts
     */
    @Query("SELECT p.category, COUNT(tp) FROM TreePlantingEntity tp " +
           "JOIN tp.qrRecordPlant p " +
           "WHERE tp.verificationStatus = 'VERIFIED' " +
           "GROUP BY p.category")
    List<Object[]> getTreeCountsByCategory();
}