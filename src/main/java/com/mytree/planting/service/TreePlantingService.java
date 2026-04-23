package com.mytree.planting.service;

import com.mytree.common.exception.ConflictException;
import com.mytree.common.exception.NotFoundException;
import com.mytree.common.util.DistrictUtil;
import com.mytree.common.util.PrivacyUtil;
import com.mytree.planting.dto.SubmitPlantingRequest;
import com.mytree.planting.dto.TreePlantingResponse;
import com.mytree.planting.entity.TreePlantingEntity;
import com.mytree.planting.entity.VerificationStatus;
import com.mytree.planting.repository.TreePlantingRepository;
import com.mytree.qr.entity.QrRecordEntity;
import com.mytree.qr.entity.QrRecordPlantEntity;
import com.mytree.qr.entity.QrRecordStatus;
import com.mytree.qr.repository.QrRecordPlantRepository;
import com.mytree.qr.repository.QrRecordRepository;
import com.mytree.users.entity.UserEntity;
import com.mytree.verification.worker.AiVerificationWorker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Service for tree planting operations
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TreePlantingService {

    private final TreePlantingRepository treePlantingRepository;
    private final QrRecordRepository qrRecordRepository;
    private final QrRecordPlantRepository qrRecordPlantRepository;
    private final DistrictUtil districtUtil;
    private final PrivacyUtil privacyUtil;
    private final AiVerificationWorker aiVerificationWorker;

    @Value("${mytree.app.base-url:https://mytree.space}")
    private String baseUrl;

    /**
     * Submit a new tree planting
     */
    @Transactional
    public TreePlantingResponse submitPlanting(SubmitPlantingRequest request, UserEntity currentUser) {
        log.info("🌱 Submit planting request from user: {}, QR: {}", currentUser.getId(), request.getQrRecordId());

        // Check idempotency - if requestId already exists, return existing planting
        if (treePlantingRepository.existsByRequestId(request.getRequestId())) {
            log.info("⚠️ Duplicate submission detected for requestId: {}", request.getRequestId());
            TreePlantingEntity existing = treePlantingRepository.findByRequestId(request.getRequestId())
                    .orElseThrow(() -> new ConflictException("PLANTING_002", "Duplicate submission"));
            return mapToResponse(existing, currentUser, true);
        }

        // Validate QR record exists and is active
        QrRecordEntity qrRecord = qrRecordRepository.findById(request.getQrRecordId())
                .orElseThrow(() -> new NotFoundException("QR_001", "QR record not found"));

        if (qrRecord.getStatus() != QrRecordStatus.ACTIVE) {
            throw new ConflictException("QR_003", "QR code is inactive");
        }

        // Validate plant ID for BATCH type
        QrRecordPlantEntity plant = null;
        if (qrRecord.getType().name().equals("BATCH")) {
            if (request.getQrRecordPlantId() == null) {
                throw new IllegalArgumentException("Plant ID is required for batch QR codes");
            }
            plant = qrRecordPlantRepository.findById(request.getQrRecordPlantId())
                    .orElseThrow(() -> new NotFoundException("QR_001", "Plant not found in QR record"));
        } else {
            // For SINGLE type, get the first plant
            List<QrRecordPlantEntity> plants = qrRecordPlantRepository.findByQrRecordId(qrRecord.getId());
            if (!plants.isEmpty()) {
                plant = plants.get(0);
            }
        }

        // Create planting entity
        TreePlantingEntity planting = TreePlantingEntity.builder()
                .qrRecord(qrRecord)
                .qrRecordPlant(plant)
                .plantedByUser(currentUser)
                .latitude(request.getLat())
                .longitude(request.getLng())
                .plantedAt(request.getPlantedAt())
                .photoUrls(request.getPhotos())
                .verificationStatus(VerificationStatus.PENDING)
                .requestId(request.getRequestId())
                .notes(request.getNotes())
                .build();

        // Mark plant as planted
        if (plant != null) {
            plant.setIsPlanted(true);
            plant.setPlantedAt(request.getPlantedAt());
            qrRecordPlantRepository.save(plant);
        }

        TreePlantingEntity savedPlanting = treePlantingRepository.save(planting);

        log.info("✅ Tree planting submitted: {} by user: {}", savedPlanting.getId(), currentUser.getId());

        // Trigger async AI verification
        aiVerificationWorker.processVerification(savedPlanting.getId());

        return mapToResponse(savedPlanting, currentUser, true);
    }

    /**
     * Get tree planting by ID (with privacy rules)
     */
    @Transactional(readOnly = true)
    public TreePlantingResponse getPlantingById(UUID id, UserEntity currentUser) {
        TreePlantingEntity planting = treePlantingRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new NotFoundException("PLANTING_001", "Tree planting not found"));

        boolean isOwner = currentUser != null && planting.getPlantedByUser().getId().equals(currentUser.getId());
        boolean isVerified = planting.isVerified();

        return mapToResponse(planting, currentUser, isOwner || isVerified);
    }

    /**
     * Get my planted trees (paginated)
     */
    @Transactional(readOnly = true)
    public Page<TreePlantingResponse> getMyPlantings(UserEntity currentUser, Pageable pageable, VerificationStatus status) {
        Page<TreePlantingEntity> plantings;
        if (status != null) {
            plantings = treePlantingRepository.findByPlantedByUserIdAndVerificationStatus(currentUser.getId(), status, pageable);
        } else {
            plantings = treePlantingRepository.findByPlantedByUserId(currentUser.getId(), pageable);
        }
        return plantings.map(p -> mapToResponse(p, currentUser, true));
    }

    /**
     * Get flagged plantings for admin review
     */
    @Transactional(readOnly = true)
    public Page<TreePlantingEntity> getFlaggedPlantings(Pageable pageable) {
        return treePlantingRepository.findByVerificationStatusOrderByCreatedAtDesc(VerificationStatus.FLAGGED, pageable);
    }

    /**
     * Approve a flagged planting
     */
    @Transactional
    public TreePlantingResponse approvePlanting(UUID id, UserEntity admin, String notes) {
        TreePlantingEntity planting = treePlantingRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("PLANTING_001", "Tree planting not found"));

        if (planting.getVerificationStatus() != VerificationStatus.FLAGGED) {
            throw new ConflictException("VERIFICATION_002", "Planting is not flagged for review");
        }

        planting.setVerificationStatus(VerificationStatus.VERIFIED);
        planting.setReviewedByUser(admin);
        planting.setReviewedAt(Instant.now());
        planting.setReviewNotes(notes);

        TreePlantingEntity saved = treePlantingRepository.save(planting);
        log.info("✅ Planting approved by admin: {} for planting: {}", admin.getId(), id);

        return mapToResponse(saved, admin, true);
    }

    /**
     * Reject a flagged planting
     */
    @Transactional
    public TreePlantingResponse rejectPlanting(UUID id, UserEntity admin, String notes) {
        TreePlantingEntity planting = treePlantingRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("PLANTING_001", "Tree planting not found"));

        if (planting.getVerificationStatus() != VerificationStatus.FLAGGED) {
            throw new ConflictException("VERIFICATION_002", "Planting is not flagged for review");
        }

        planting.setVerificationStatus(VerificationStatus.REJECTED);
        planting.setReviewedByUser(admin);
        planting.setReviewedAt(Instant.now());
        planting.setReviewNotes(notes);

        TreePlantingEntity saved = treePlantingRepository.save(planting);
        log.info("❌ Planting rejected by admin: {} for planting: {}", admin.getId(), id);

        return mapToResponse(saved, admin, true);
    }

    /**
     * Map entity to response DTO
     */
    private TreePlantingResponse mapToResponse(TreePlantingEntity planting, UserEntity currentUser, boolean showFullDetails) {
        QrRecordPlantEntity plant = planting.getQrRecordPlant();

        TreePlantingResponse.PlantInfo plantInfo = null;
        if (plant != null) {
            plantInfo = TreePlantingResponse.PlantInfo.builder()
                    .name(plant.getPlantName())
                    .category(plant.getCategory() != null ? plant.getCategory().name() : null)
                    .size(plant.getSize() != null ? plant.getSize().name() : null)
                    .build();
        }

        boolean isOwner = currentUser != null && planting.getPlantedByUser().getId().equals(currentUser.getId());
        boolean isVerified = planting.isVerified();
        boolean showExact = privacyUtil.shouldShowExactCoordinates(isOwner, isVerified);

        BigDecimal lat = planting.getLatitude();
        BigDecimal lng = planting.getLongitude();
        Boolean approximate = !showExact;

        if (!showExact) {
            BigDecimal[] blurred = privacyUtil.blurCoordinates(lat, lng);
            lat = blurred[0];
            lng = blurred[1];
        }

        String district = districtUtil.getDistrict(planting.getLatitude(), planting.getLongitude());

        TreePlantingResponse.LocationInfo locationInfo = TreePlantingResponse.LocationInfo.builder()
                .lat(lat)
                .lng(lng)
                .district(district)
                .approximate(approximate)
                .build();

        TreePlantingResponse.AiVerificationInfo aiInfo = null;
        if (planting.getAiSimilarityScore() != null) {
            aiInfo = TreePlantingResponse.AiVerificationInfo.builder()
                    .similarityScore(planting.getAiSimilarityScore())
                    .justification(planting.getAiJustification())
                    .model(planting.getAiModel())
                    .verifiedAt(planting.getAiVerifiedAt())
                    .build();
        }

        TreePlantingResponse.PlanterInfo planterInfo = null;
        if (showFullDetails) {
            TreePlantingResponse.PlanterInfo.PlanterInfoBuilder builder = TreePlantingResponse.PlanterInfo.builder()
                    .id(planting.getPlantedByUser().getId())
                    .name(planting.getPlantedByUser().getName());
            if (isOwner) {
                builder.phoneE164(planting.getPlantedByUser().getPhoneE164());
            }
            planterInfo = builder.build();
        }

        String mapUrl = baseUrl + "/map?tree=" + planting.getId();

        TreePlantingResponse.TreePlantingResponseBuilder builder = TreePlantingResponse.builder()
                .treePlantingId(planting.getId())
                .plant(plantInfo)
                .location(locationInfo)
                .verificationStatus(planting.getVerificationStatus().name())
                .plantedAt(planting.getPlantedAt())
                .photos(planting.getPhotoUrls())
                .aiVerification(aiInfo)
                .planter(planterInfo)
                .mapUrl(mapUrl);

        if (showFullDetails) {
            builder.message("Tree planting submitted successfully. AI verification in progress.")
                    .submittedAt(planting.getCreatedAt());
        }

        return builder.build();
    }
}