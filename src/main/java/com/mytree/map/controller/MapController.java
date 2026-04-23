package com.mytree.map.controller;

import com.mytree.common.dto.ApiResponse;
import com.mytree.map.service.MapService;
import com.mytree.map.service.MapTreeDto;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

/**
 * Controller for map-related queries.
 */
@RestController
@RequestMapping("/api/map")
@RequiredArgsConstructor
public class MapController {

    private final MapService mapService;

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
    @GetMapping("/trees")
    public ResponseEntity<ApiResponse<Page<MapTreeDto>>> getTreesInBoundingBox(
            @RequestParam("minLat") BigDecimal minLat,
            @RequestParam("maxLat") BigDecimal maxLat,
            @RequestParam("minLng") BigDecimal minLng,
            @RequestParam("maxLng") BigDecimal maxLng,
            @RequestParam(value = "category", required = false) String category,
            @PageableDefault(size = 50) Pageable pageable) {

        Page<MapTreeDto> trees = mapService.getTreesInBoundingBox(
                minLat, maxLat, minLng, maxLng, category, pageable);

        return ResponseEntity.ok(ApiResponse.success("Trees in bounding box", trees));
    }
}