package com.mytree.map.service;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * DTO for displaying trees on a map.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MapTreeDto {
    private UUID id;
    private BigDecimal lat;
    private BigDecimal lng;
    private String plantName;
    private String category;
    private Instant verifiedAt;
}