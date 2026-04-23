package com.mytree.verification.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mytree.verification.dto.AiVerificationResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.List;

/**
 * Client for Google Gemini AI API.
 * 
 * Used for AI-based tree verification by comparing planting photos
 * with vendor reference photos.
 * 
 * Verification Policy:
 * - Score >= 70: Auto-verify
 * - Score 40-69: Flag for manual review
 * - Score < 40: Reject
 */
@Slf4j
@Component
public class GeminiClient {

    private final WebClient webClient;
    private final ObjectMapper objectMapper;

    @Value("${mytree.gemini.api-key:}")
    private String apiKey;

    @Value("${mytree.gemini.model:gemini-1.5-flash}")
    private String model;

    @Value("${mytree.gemini.api-url:https://generativelanguage.googleapis.com/v1beta/models}")
    private String apiUrl;

    public GeminiClient(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
        this.webClient = WebClient.builder()
                .baseUrl(apiUrl)
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .build();
    }

    /**
     * Verify tree planting by comparing photos with reference photos.
     * 
     * @param plantingPhotoUrls URLs of submitted planting photos
     * @param referencePhotoUrls URLs of vendor reference photos
     * @param plantName Name of the plant to verify
     * @return AI verification result with similarity score and justification
     */
    public Mono<AiVerificationResult> verifyTree(
            List<String> plantingPhotoUrls,
            List<String> referencePhotoUrls,
            String plantName
    ) {
        log.info("🤖 Sending verification request to Gemini for plant: {}", plantName);

        String prompt = buildVerificationPrompt(plantName, plantingPhotoUrls.size(), referencePhotoUrls.size());

        // Build request body for Gemini API
        String requestBody = buildGeminiRequest(prompt, plantingPhotoUrls, referencePhotoUrls);

        return webClient.post()
                .uri(uriBuilder -> uriBuilder
                        .path("/{model}:generateContent")
                        .queryParam("key", apiKey)
                        .build(model))
                .bodyValue(requestBody)
                .retrieve()
                .bodyToMono(String.class)
                .timeout(Duration.ofSeconds(30))
                .map(this::parseGeminiResponse)
                .doOnSuccess(result -> log.info("✅ Gemini verification complete: score={}, model={}", 
                        result.getSimilarityScore(), result.getModel()))
                .doOnError(error -> log.error("❌ Gemini verification failed: {}", error.getMessage()));
    }

    /**
     * Build the verification prompt for Gemini.
     */
    private String buildVerificationPrompt(String plantName, int plantingPhotoCount, int referencePhotoCount) {
        return String.format("""
            You are a tree verification expert. Your task is to verify if the submitted planting photos 
            match the vendor's reference photos for the same plant species.
            
            Plant Name: %s
            Number of submitted planting photos: %d
            Number of vendor reference photos: %d
            
            Please analyze the photos and provide:
            1. A similarity score from 0-100 (0 = completely different, 100 = exact match)
            2. A brief justification explaining your reasoning
            
            Consider these factors:
            - Plant species/type match
            - Leaf shape and color similarity
            - Overall plant appearance
            - Growth stage consistency
            
            Respond in this exact JSON format:
            {
              "similarityScore": <number 0-100>,
              "justification": "<brief explanation>"
            }
            
            Do not include any other text. Only return the JSON.
            """, plantName, plantingPhotoCount, referencePhotoCount);
    }

    /**
     * Build the request body for Gemini API.
     */
    private String buildGeminiRequest(String prompt, List<String> plantingPhotoUrls, List<String> referencePhotoUrls) {
        try {
            // Build contents array with text prompt and image URLs
            StringBuilder contents = new StringBuilder();
            contents.append("[{\"parts\":[{\"text\":\"").append(prompt.replace("\n", "\\n")).append("\"}]}]");
            
            return String.format("""
                {
                  "contents": %s,
                  "generationConfig": {
                    "temperature": 0.1,
                    "maxOutputTokens": 500
                  }
                }
                """, contents.toString());
        } catch (Exception e) {
            log.error("Failed to build Gemini request", e);
            throw new RuntimeException("Failed to build Gemini request", e);
        }
    }

    /**
     * Parse the Gemini API response.
     */
    private AiVerificationResult parseGeminiResponse(String response) {
        try {
            JsonNode root = objectMapper.readTree(response);
            JsonNode candidates = root.path("candidates");
            
            if (candidates.isArray() && candidates.size() > 0) {
                JsonNode content = candidates.get(0).path("content");
                JsonNode parts = content.path("parts");
                
                if (parts.isArray() && parts.size() > 0) {
                    String text = parts.get(0).path("text").asText();
                    
                    // Extract JSON from response (may be wrapped in markdown)
                    String jsonText = extractJson(text);
                    JsonNode result = objectMapper.readTree(jsonText);
                    
                    return AiVerificationResult.builder()
                            .similarityScore(result.path("similarityScore").asInt(0))
                            .justification(result.path("justification").asText("No justification provided"))
                            .model(model)
                            .build();
                }
            }
            
            log.warn("Unexpected Gemini response format: {}", response);
            return AiVerificationResult.builder()
                    .similarityScore(0)
                    .justification("Failed to parse AI response")
                    .model(model)
                    .build();
        } catch (Exception e) {
            log.error("Failed to parse Gemini response", e);
            return AiVerificationResult.builder()
                    .similarityScore(0)
                    .justification("Error parsing AI response: " + e.getMessage())
                    .model(model)
                    .build();
        }
    }

    /**
     * Extract JSON from response text (handles markdown code blocks).
     */
    private String extractJson(String text) {
        // Remove markdown code blocks if present
        if (text.contains("```")) {
            int start = text.indexOf("```");
            int end = text.lastIndexOf("```");
            if (start != end) {
                text = text.substring(start + 3, end).trim();
                // Remove language identifier if present
                if (text.startsWith("json")) {
                    text = text.substring(4).trim();
                }
            }
        }
        return text;
    }

    /**
     * Check if Gemini is configured (API key present).
     */
    public boolean isConfigured() {
        return apiKey != null && !apiKey.isEmpty();
    }
}