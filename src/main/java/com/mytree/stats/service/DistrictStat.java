package com.mytree.stats.service;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for district-level statistics.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DistrictStat {
    private String name;
    private long count;
    private double percentage;
}