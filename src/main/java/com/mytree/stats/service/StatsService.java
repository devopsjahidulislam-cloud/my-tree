package com.mytree.stats.service;

import com.mytree.common.util.DistrictUtil;
import com.mytree.planting.repository.TreePlantingRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Service for dashboard statistics.
 * 
 * Provides counters for today, this week, month, year, and all-time tree counts.
 * Uses Redis caching if available, otherwise falls back to direct DB queries.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class StatsService {

    private final TreePlantingRepository treePlantingRepository;
    private final StringRedisTemplate redisTemplate;
    private final DistrictUtil districtUtil;

    private static final String CACHE_KEY_STATS = "mytree:stats:home";
    private static final Duration CACHE_TTL = Duration.ofMinutes(5);

    /**
     * Get dashboard statistics.
     */
    public HomeStats getHomeStats() {
        // Try cache first
        try {
            String cached = redisTemplate.opsForValue().get(CACHE_KEY_STATS);
            if (cached != null) {
                log.debug("📊 Returning cached home stats");
                return parseCachedStats(cached);
            }
        } catch (Exception e) {
            log.debug("Redis not available, computing stats from DB");
        }

        // Compute from DB
        HomeStats stats = HomeStats.builder()
                .today(treePlantingRepository.countTreesPlantedToday())
                .thisWeek(treePlantingRepository.countTreesPlantedThisWeek())
                .thisMonth(treePlantingRepository.countTreesPlantedThisMonth())
                .thisYear(treePlantingRepository.countTreesPlantedThisYear())
                .allTime(treePlantingRepository.count())
                .verifiedCount(treePlantingRepository.countVerifiedTrees())
                .build();

        // Calculate derived fields
        long total = stats.getAllTime();
        stats.setPendingCount(total - stats.getVerifiedCount() - stats.getRejectedCount());
        stats.setVerifiedPercentage(total > 0 ? 
                Math.round((stats.getVerifiedCount() * 100.0) / total * 10.0) / 10.0 : 0.0);

        // Cache the result
        try {
            redisTemplate.opsForValue().set(CACHE_KEY_STATS, serializeStats(stats), CACHE_TTL);
        } catch (Exception e) {
            log.warn("Failed to cache stats: {}", e.getMessage());
        }

        return stats;
    }

    /**
     * Get district-wise tree aggregation.
     */
    public List<DistrictStat> getDistrictStats(int limit) {
        List<Object[]> results = treePlantingRepository.getVerifiedTreeCoordinates();
        
        // Compute district from coordinates and count
        Map<String, Long> districtCounts = results.stream()
                .collect(Collectors.groupingBy(
                        row -> districtUtil.getDistrict(
                                (BigDecimal) row[0], (BigDecimal) row[1]),
                        Collectors.counting()
                ));

        long totalTrees = districtCounts.values().stream().mapToLong(Long::longValue).sum();

        return districtCounts.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(limit)
                .map(entry -> DistrictStat.builder()
                        .name(entry.getKey())
                        .count(entry.getValue())
                        .percentage(totalTrees > 0 ? 
                                Math.round((entry.getValue() * 100.0) / totalTrees * 100.0) / 100.0 : 0.0)
                        .build())
                .collect(Collectors.toList());
    }

    /**
     * Get category-wise tree aggregation.
     */
    public List<CategoryStat> getCategoryStats() {
        List<Object[]> results = treePlantingRepository.getTreeCountsByCategory();
        long totalTrees = results.stream().mapToLong(row -> (Long) row[1]).sum();

        return results.stream()
                .map(row -> CategoryStat.builder()
                        .name((String) row[0])
                        .count((Long) row[1])
                        .percentage(totalTrees > 0 ? 
                                Math.round(((Long) row[1] * 100.0) / totalTrees * 100.0) / 100.0 : 0.0)
                        .build())
                .sorted((a, b) -> Long.compare(b.getCount(), a.getCount()))
                .collect(Collectors.toList());
    }

    /**
     * Invalidate stats cache.
     */
    public void invalidateCache() {
        try {
            redisTemplate.delete(CACHE_KEY_STATS);
        } catch (Exception e) {
            log.warn("Failed to invalidate cache: {}", e.getMessage());
        }
    }

    private String serializeStats(HomeStats stats) {
        return String.format("%d,%d,%d,%d,%d,%d,%.1f",
                stats.getToday(), stats.getThisWeek(), stats.getThisMonth(),
                stats.getThisYear(), stats.getAllTime(), stats.getVerifiedCount(),
                stats.getVerifiedPercentage());
    }

    private HomeStats parseCachedStats(String cached) {
        String[] parts = cached.split(",");
        return HomeStats.builder()
                .today(Long.parseLong(parts[0]))
                .thisWeek(Long.parseLong(parts[1]))
                .thisMonth(Long.parseLong(parts[2]))
                .thisYear(Long.parseLong(parts[3]))
                .allTime(Long.parseLong(parts[4]))
                .verifiedCount(Long.parseLong(parts[5]))
                .verifiedPercentage(Double.parseDouble(parts[6]))
                .build();
    }
}