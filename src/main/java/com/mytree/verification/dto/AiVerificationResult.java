package com.mytree.verification.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for AI verification result from Gemini API.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiVerificationResult {

    /**
     * Similarity score from 0-100
     */
    private int similarityScore;

    /**
     * Justification for the score
     */
    private String justification;

    /**
     * AI model used for verification
     */
    private String model;
}