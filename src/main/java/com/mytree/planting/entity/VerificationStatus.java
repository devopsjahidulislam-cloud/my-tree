package com.mytree.planting.entity;

/**
 * Verification status for tree plantings
 * 
 * PENDING: Waiting for AI verification
 * VERIFIED: AI confirmed photos match
 * FLAGGED: Needs manual review
 * REJECTED: Photos don't match
 */
public enum VerificationStatus {
    PENDING,
    VERIFIED,
    FLAGGED,
    REJECTED
}