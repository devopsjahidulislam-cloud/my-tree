package com.mytree.stats.service;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for home dashboard statistics.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HomeStats {
    private long today;
    private long thisWeek;
    private long thisMonth;
    private long thisYear;
    private long allTime;
    private long verifiedCount;
    private long pendingCount;
    private long flaggedCount;
    private long rejectedCount;
    private double verifiedPercentage;
}