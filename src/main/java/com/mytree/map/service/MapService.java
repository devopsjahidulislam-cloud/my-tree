package com.mytree.map.service;

import com.mytree.common.util.PrivacyUtil;
import com.mytree.planting.entity.TreePlantingEntity;
import com.mytree.planting.repository.TreePlantingRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service for map-related queries.
 * 
 * Provides bounding box queries for displaying trees on a map.
 * Only returns VERIFIED trees to the public.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MapService {

    private final TreePlantingRepository treePlantingRepository;
    private final PrivacyUtil privacyUtil;

    /**
     * Get verified trees within a bounding box.
     * 
     * @param minLat Minimum latitude
     * @param maxLat Maximum latitude
     * @param minLng Minimum longitude
     * @param maxLng Maximum longitude
     * @param category Optional category filter
     * @param pageable Pagination
     * @return Page of map tree DTOs
     */
    @Transactional(readOnly = true)
    public Page<MapTreeDto> getTreesInBoundingBox(
            BigDecimal minLat, BigDecimal maxLat,
            BigDecimal minLng, BigDecimal maxLng,
            String category, Pageable pageable) {

        log.info("🗺️ Querying trees in bbox: [{}, {}, {}, {}], category: {}",
                minLat, minLng, maxLat, maxLng, category);

        Page<TreePlantingEntity> trees;
        if (category != null && !category.isEmpty() && !"ALL".equalsIgnoreCase(category)) {
            trees = treePlantingRepository.findVerifiedTreesInBoundingBoxWithCategory(
                    minLat, maxLat, minLng, maxLng, category, pageable);
        } else {
            trees = treePlantingRepository.findVerifiedTreesInBoundingBox(
                    minLat, maxLat, minLng, maxLng, pageable);
        }

        return trees.map(this::toMapTreeDto);
    }

    /**
     * Convert entity to map DTO.
     */
    private MapTreeDto toMapTreeDto(TreePlantingEntity entity) {
        String plantName = entity.getQrRecordPlant() != null ?
                entity.getQrRecordPlant().getPlantName() : "Unknown";
        String category = entity.getQrRecordPlant() != null && entity.getQrRecordPlant().getCategory() != null ?
                entity.getQrRecordPlant().getCategory().name() : null;

        return MapTreeDto.builder()
                .id(entity.getId())
                .lat(entity.getLatitude())
                .lng(entity.getLongitude())
                .plantName(plantName)
                .category(category)
                .verifiedAt(entity.getAiVerifiedAt() != null ? entity.getAiVerifiedAt() : entity.getCreatedAt())
                .build();
    }
}