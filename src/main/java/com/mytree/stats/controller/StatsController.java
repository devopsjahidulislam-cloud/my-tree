package com.mytree.stats.controller;

import com.mytree.common.dto.ApiResponse;
import com.mytree.stats.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller for dashboard statistics.
 */
@RestController
@RequestMapping("/api/stats")
@RequiredArgsConstructor
public class StatsController {

    private final StatsService statsService;

    /**
     * Get home dashboard statistics.
     * 
     * @return HomeStats with counters
     */
    @GetMapping("/home")
    public ResponseEntity<ApiResponse<HomeStats>> getHomeStats() {
        HomeStats stats = statsService.getHomeStats();
        return ResponseEntity.ok(ApiResponse.success("Home statistics", stats));
    }

    /**
     * Get district-wise tree aggregation.
     * 
     * @param limit Number of top districts to return (default 10)
     * @return List of district stats
     */
    @GetMapping("/districts")
    public ResponseEntity<ApiResponse<List<DistrictStat>>> getDistrictStats(
            @RequestParam(value = "limit", defaultValue = "10") int limit) {
        List<DistrictStat> districts = statsService.getDistrictStats(limit);
        return ResponseEntity.ok(ApiResponse.success("District statistics", districts));
    }

    /**
     * Get category-wise tree aggregation.
     * 
     * @return List of category stats
     */
    @GetMapping("/categories")
    public ResponseEntity<ApiResponse<List<CategoryStat>>> getCategoryStats() {
        List<CategoryStat> categories = statsService.getCategoryStats();
        return ResponseEntity.ok(ApiResponse.success("Category statistics", categories));
    }
}