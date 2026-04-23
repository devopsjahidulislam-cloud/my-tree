package com.mytree.verification.service;

import com.mytree.common.exception.NotFoundException;
import com.mytree.planting.entity.TreePlantingEntity;
import com.mytree.planting.entity.VerificationStatus;
import com.mytree.planting.repository.TreePlantingRepository;
import com.mytree.qr.entity.QrRecordPlantEntity;
import com.mytree.qr.entity.VendorPhotoEntity;
import com.mytree.verification.client.GeminiClient;
import com.mytree.verification.dto.AiVerificationResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Service for AI-based tree verification.
 * 
 * Uses Gemini AI to compare planting photos with vendor reference photos
 * and automatically determines verification status based on thresholds.
 * 
 * Verification Policy:
 * - Score >= autoVerifyThreshold: Auto-verify
 * - Score >= flagThreshold: Flag for manual review
 * - Score < flagThreshold: Reject
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class VerificationService {

    private final TreePlantingRepository treePlantingRepository;
    private final QrRecordPlantRepository qrRecordPlantRepository;
    private final GeminiClient geminiClient;

    @Value("${mytree.verification.auto-verify-threshold:70}")
    private int autoVerifyThreshold;

    @Value("${mytree.verification.flag-threshold:40}")
    private int flagThreshold;

    /**
     * Run AI verification for a tree planting.
     * 
     * @param plantingId The tree planting ID to verify
     */
    @Transactional
    public void verifyPlanting(UUID plantingId) {
        log.info("🤖 Starting AI verification for planting: {}", plantingId);

        TreePlantingEntity planting = treePlantingRepository.findById(plantingId)
                .orElseThrow(() -> new NotFoundException("PLANTING_001", "Tree planting not found"));

        if (!geminiClient.isConfigured()) {
            log.warn("⚠️ Gemini API not configured, skipping AI verification for planting: {}", plantingId);
            return;
        }

        // Get reference photos from QR record plant
        QrRecordPlantEntity plant = planting.getQrRecordPlant();
        if (plant == null) {
            log.warn("⚠️ No plant associated with planting: {}, skipping verification", plantingId);
            return;
        }

        List<String> referencePhotos = plant.getPhotos().stream()
                .map(VendorPhotoEntity::getUrl)
                .toList();
        List<String> plantingPhotos = planting.getPhotoUrls();

        if (referencePhotos == null || referencePhotos.isEmpty()) {
            log.warn("⚠️ No reference photos for plant: {}, skipping verification", plant.getId());
            return;
        }

        if (plantingPhotos == null || plantingPhotos.isEmpty()) {
            log.warn("⚠️ No planting photos for planting: {}, skipping verification", plantingId);
            return;
        }

        // Call Gemini AI for verification
        geminiClient.verifyTree(plantingPhotos, referencePhotos, plant.getPlantName())
                .subscribe(result -> {
                    try {
                        processVerificationResult(planting, result);
                    } catch (Exception e) {
                        log.error("❌ Failed to process verification result for planting: {}", plantingId, e);
                    }
                });
    }

    /**
     * Process the AI verification result and update planting status.
     */
    private void processVerificationResult(TreePlantingEntity planting, AiVerificationResult result) {
        int score = result.getSimilarityScore();
        VerificationStatus newStatus;

        if (score >= autoVerifyThreshold) {
            newStatus = VerificationStatus.VERIFIED;
            log.info("✅ Auto-verified planting: {} with score: {}", planting.getId(), score);
        } else if (score >= flagThreshold) {
            newStatus = VerificationStatus.FLAGGED;
            log.info("⚠️ Flagged planting: {} for manual review with score: {}", planting.getId(), score);
        } else {
            newStatus = VerificationStatus.REJECTED;
            log.info("❌ Rejected planting: {} with score: {}", planting.getId(), score);
        }

        // Update planting with AI verification results
        planting.setVerificationStatus(newStatus);
        planting.setAiSimilarityScore(java.math.BigDecimal.valueOf(score));
        planting.setAiJustification(result.getJustification());
        planting.setAiModel(result.getModel());
        planting.setAiVerifiedAt(Instant.now());

        treePlantingRepository.save(planting);
        log.info("📝 Updated planting: {} with status: {}", planting.getId(), newStatus);
    }

    /**
     * Get flagged plantings for manual review.
     */
    @Transactional(readOnly = true)
    public Page<TreePlantingEntity> getFlaggedPlantings(Pageable pageable) {
        return treePlantingRepository.findByVerificationStatusOrderByCreatedAtDesc(VerificationStatus.FLAGGED, pageable);
    }

    /**
     * Approve a flagged planting.
     */
    @Transactional
    public TreePlantingEntity approvePlanting(UUID plantingId, UUID adminId, String notes) {
        TreePlantingEntity planting = treePlantingRepository.findById(plantingId)
                .orElseThrow(() -> new NotFoundException("PLANTING_001", "Tree planting not found"));

        if (planting.getVerificationStatus() != VerificationStatus.FLAGGED) {
            throw new IllegalStateException("Planting is not flagged for review");
        }

        planting.setVerificationStatus(VerificationStatus.VERIFIED);
        planting.setReviewedByUserId(adminId);
        planting.setReviewedAt(Instant.now());
        planting.setReviewNotes(notes);

        TreePlantingEntity saved = treePlantingRepository.save(planting);
        log.info("✅ Admin approved planting: {} by admin: {}", plantingId, adminId);
        return saved;
    }

    /**
     * Reject a flagged planting.
     */
    @Transactional
    public TreePlantingEntity rejectPlanting(UUID plantingId, UUID adminId, String notes) {
        TreePlantingEntity planting = treePlantingRepository.findById(plantingId)
                .orElseThrow(() -> new NotFoundException("PLANTING_001", "Tree planting not found"));

        if (planting.getVerificationStatus() != VerificationStatus.FLAGGED) {
            throw new IllegalStateException("Planting is not flagged for review");
        }

        planting.setVerificationStatus(VerificationStatus.REJECTED);
        planting.setReviewedByUserId(adminId);
        planting.setReviewedAt(Instant.now());
        planting.setReviewNotes(notes);

        TreePlantingEntity saved = treePlantingRepository.save(planting);
        log.info("❌ Admin rejected planting: {} by admin: {}", plantingId, adminId);
        return saved;
    }

    /**
     * Get verification statistics.
     */
    @Transactional(readOnly = true)
    public VerificationStats getStats() {
        long pending = treePlantingRepository.countByVerificationStatus(VerificationStatus.PENDING);
        long flagged = treePlantingRepository.countByVerificationStatus(VerificationStatus.FLAGGED);
        long verified = treePlantingRepository.countByVerificationStatus(VerificationStatus.VERIFIED);
        long rejected = treePlantingRepository.countByVerificationStatus(VerificationStatus.REJECTED);

        return VerificationStats.builder()
                .pending(pending)
                .flagged(flagged)
                .verified(verified)
                .rejected(rejected)
                .build();
    }
}