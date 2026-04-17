package com.mytree.vendors.repository;

import com.mytree.vendors.entity.VendorEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Repository for VendorEntity operations
 */
@Repository
public interface VendorRepository extends JpaRepository<VendorEntity, UUID> {

    /**
     * Find vendor by user ID
     */
    Optional<VendorEntity> findByUserId(UUID userId);

    /**
     * Find vendor by name (case-insensitive)
     */
    Optional<VendorEntity> findByNameIgnoreCase(String name);

    /**
     * Find all active vendors
     */
    Page<VendorEntity> findByIsActiveTrue(Pageable pageable);

    /**
     * Check if vendor exists by user ID
     */
    boolean existsByUserId(UUID userId);

    /**
     * Search vendors by name
     */
    @Query("SELECT v FROM VendorEntity v WHERE LOWER(v.name) LIKE LOWER(CONCAT('%', :search, '%'))")
    Page<VendorEntity> searchByName(@Param("search") String search, Pageable pageable);
}
