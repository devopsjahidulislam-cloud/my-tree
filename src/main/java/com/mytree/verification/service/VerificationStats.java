package com.mytree.verification.service;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for verification statistics.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VerificationStats {
    private long pending;
    private long flagged;
    private long verified;
    private long rejected;
}