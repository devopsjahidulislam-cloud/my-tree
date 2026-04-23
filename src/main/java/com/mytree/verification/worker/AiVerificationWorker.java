package com.mytree.verification.worker;

import com.mytree.planting.entity.TreePlantingEntity;
import com.mytree.planting.entity.VerificationStatus;
import com.mytree.planting.repository.TreePlantingRepository;
import com.mytree.qr.entity.QrRecordPlantEntity;
import com.mytree.qr.entity.VendorPhotoEntity;
import com.mytree.verification.client.GeminiClient;
import com.mytree.verification.dto.AiVerificationResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * Async worker for AI-based tree verification.
 * 
 * Processes verification jobs in the background to avoid blocking
 * the main request thread during planting submission.
 * 
 * Verification Policy:
 * - Score >= autoVerifyThreshold: Auto-verify
 * - Score >= flagThreshold: Flag for manual review  
 * - Score < flagThreshold: Reject
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AiVerificationWorker {

    private final TreePlantingRepository treePlantingRepository;
    private final GeminiClient geminiClient;

    @Value("${mytree.verification.auto-verify-threshold:70}")
    private int autoVerifyThreshold;

    @Value("${mytree.verification.flag-threshold:40}")
    private int flagThreshold;

    /**
     * Process AI verification for a tree planting asynchronously.
     * 
     * @param plantingId The tree planting ID to verify
     * @return CompletableFuture for async tracking
     */
    @Async("verificationExecutor")
    public CompletableFuture<Boolean> processVerification(UUID plantingId) {
        log.info("🤖 [Worker] Starting AI verification for planting: {}", plantingId);

        try {
            TreePlantingEntity planting = treePlantingRepository.findById(plantingId)
                    .orElseThrow(() -> new RuntimeException("Tree planting not found: " + plantingId));

            if (!geminiClient.isConfigured()) {
                log.warn("⚠️ [Worker] Gemini API not configured, skipping verification for: {}", plantingId);
                return CompletableFuture.completedFuture(false);
            }

            QrRecordPlantEntity plant = planting.getQrRecordPlant();
            if (plant == null) {
                log.warn("⚠️ [Worker] No plant associated with planting: {}", plantingId);
                return CompletableFuture.completedFuture(false);
            }

            List<String> referencePhotos = plant.getPhotos().stream()
                    .map(VendorPhotoEntity::getUrl)
                    .toList();
            List<String> plantingPhotos = planting.getPhotoUrls();

            if (referencePhotos == null || referencePhotos.isEmpty()) {
                log.warn("⚠️ [Worker] No reference photos for plant: {}", plant.getId());
                return CompletableFuture.completedFuture(false);
            }

            if (plantingPhotos == null || plantingPhotos.isEmpty()) {
                log.warn("⚠️ [Worker] No planting photos for planting: {}", plantingId);
                return CompletableFuture.completedFuture(false);
            }

            // Call Gemini AI for verification (blocking call in async thread)
            AiVerificationResult result = geminiClient.verifyTree(plantingPhotos, referencePhotos, plant.getPlantName())
                    .block();

            if (result == null) {
                log.error("❌ [Worker] Gemini returned null for planting: {}", plantingId);
                return CompletableFuture.completedFuture(false);
            }

            // Process the result
            boolean success = applyVerificationResult(planting, result);
            log.info("📝 [Worker] Verification complete for planting: {}, success: {}", plantingId, success);
            return CompletableFuture.completedFuture(success);

        } catch (Exception e) {
            log.error("❌ [Worker] Verification failed for planting: {}", plantingId, e);
            return CompletableFuture.completedFuture(false);
        }
    }

    /**
     * Apply the AI verification result to the planting entity.
     */
    private boolean applyVerificationResult(TreePlantingEntity planting, AiVerificationResult result) {
        int score = result.getSimilarityScore();
        VerificationStatus newStatus;

        if (score >= autoVerifyThreshold) {
            newStatus = VerificationStatus.VERIFIED;
            log.info("✅ [Worker] Auto-verified planting: {} with score: {}", planting.getId(), score);
        } else if (score >= flagThreshold) {
            newStatus = VerificationStatus.FLAGGED;
            log.info("⚠️ [Worker] Flagged planting: {} for manual review with score: {}", planting.getId(), score);
        } else {
            newStatus = VerificationStatus.REJECTED;
            log.info("❌ [Worker] Rejected planting: {} with score: {}", planting.getId(), score);
        }

        // Update planting with AI verification results
        planting.setVerificationStatus(newStatus);
        planting.setAiSimilarityScore(java.math.BigDecimal.valueOf(score));
        planting.setAiJustification(result.getJustification());
        planting.setAiModel(result.getModel());
        planting.setAiVerifiedAt(Instant.now());

        treePlantingRepository.save(planting);
        return true;
    }
}