package com.mytree.qr.service;

import com.mytree.common.exception.ForbiddenException;
import com.mytree.common.exception.NotFoundException;
import com.mytree.qr.dto.*;
import com.mytree.qr.dto.QrRecordResponse.PhotoInfo;
import com.mytree.qr.dto.QrRecordResponse.PlantInfo;
import com.mytree.qr.dto.QrScanResponse.PhotoScanInfo;
import com.mytree.qr.dto.QrScanResponse.PlantScanInfo;
import com.mytree.qr.entity.*;
import com.mytree.qr.repository.QrRecordPlantRepository;
import com.mytree.qr.repository.QrRecordRepository;
import com.mytree.qr.repository.VendorPhotoRepository;
import com.mytree.users.entity.UserEntity;
import com.mytree.vendors.entity.VendorEntity;
import com.mytree.vendors.repository.VendorRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service for QR code record management
 * 
 * Handles creation of single and batch QR codes.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class QrService {

    private final QrRecordRepository qrRecordRepository;
    private final QrRecordPlantRepository qrRecordPlantRepository;
    private final VendorPhotoRepository vendorPhotoRepository;
    private final VendorRepository vendorRepository;
    private final QrPngService qrPngService;

    @Value("${app.base-url:https://mytree.space}")
    private String baseUrl;

    /**
     * Create a single QR code record
     */
    @Transactional
    public QrRecordResponse createSingleQr(CreateSingleQrRequest request, UserEntity currentUser) {
        log.info("Creating single QR for user: {}, plant: {}", currentUser.getId(), request.getPlantName());

        // Find or create vendor for this user
        VendorEntity vendor = findOrCreateVendorForUser(currentUser);

        // Create QR record
        QrRecordEntity qrRecord = QrRecordEntity.builder()
                .type(QrRecordType.SINGLE)
                .vendor(vendor)
                .createdByUser(currentUser)
                .status(QrRecordStatus.ACTIVE)
                .build();

        // Create plant
        QrRecordPlantEntity plant = QrRecordPlantEntity.builder()
                .plantName(request.getPlantName())
                .category(request.getCategory())
                .size(request.getSize())
                .description(request.getDescription())
                .isPlanted(false)
                .build();

        qrRecord.addPlant(plant);

        // Save QR record (cascades to plant)
        qrRecord = qrRecordRepository.save(qrRecord);

        // Generate QR URL
        String qrUrl = qrPngService.generateQrUrl(qrRecord.getId());
        qrRecord.setQrUrl(qrUrl);
        qrRecord = qrRecordRepository.save(qrRecord);

        // Add reference photos if provided
        if (request.getReferencePhotos() != null && !request.getReferencePhotos().isEmpty()) {
            addPhotosToPlant(plant, request.getReferencePhotos());
        }

        log.info("Created single QR record: {} for plant: {}", qrRecord.getId(), plant.getPlantName());

        return mapToResponse(qrRecord);
    }

    /**
     * Create a batch QR code record with multiple plants
     */
    @Transactional
    public QrRecordResponse createBatchQr(CreateBatchQrRequest request, UserEntity currentUser) {
        log.info("Creating batch QR for user: {}, batch: {}, plants: {}", 
                currentUser.getId(), request.getBatchName(), request.getPlants().size());

        // Find or create vendor for this user
        VendorEntity vendor = findOrCreateVendorForUser(currentUser);

        // Create QR record
        QrRecordEntity qrRecord = QrRecordEntity.builder()
                .type(QrRecordType.BATCH)
                .vendor(vendor)
                .createdByUser(currentUser)
                .batchName(request.getBatchName())
                .status(QrRecordStatus.ACTIVE)
                .build();

        // Create plants
        for (CreateBatchQrRequest.BatchPlantItem item : request.getPlants()) {
            QrRecordPlantEntity plant = QrRecordPlantEntity.builder()
                    .plantName(item.getPlantName())
                    .category(parseCategory(item.getCategory()))
                    .size(parseSize(item.getSize()))
                    .description(item.getDescription())
                    .isPlanted(false)
                    .build();

            qrRecord.addPlant(plant);
        }

        // Save QR record (cascades to plants)
        qrRecord = qrRecordRepository.save(qrRecord);

        // Generate QR URL
        String qrUrl = qrPngService.generateQrUrl(qrRecord.getId());
        qrRecord.setQrUrl(qrUrl);
        qrRecord = qrRecordRepository.save(qrRecord);

        // Add reference photos for each plant
        List<QrRecordPlantEntity> savedPlants = qrRecord.getPlants();
        for (int i = 0; i < request.getPlants().size(); i++) {
            CreateBatchQrRequest.BatchPlantItem item = request.getPlants().get(i);
            if (item.getReferencePhotos() != null && !item.getReferencePhotos().isEmpty()) {
                addPhotosToPlant(savedPlants.get(i), item.getReferencePhotos());
            }
        }

        log.info("Created batch QR record: {} with {} plants", qrRecord.getId(), savedPlants.size());

        return mapToResponse(qrRecord);
    }

    /**
     * Get QR record by ID (for authenticated users)
     */
    @Transactional(readOnly = true)
    public QrRecordResponse getQrRecord(UUID recordId) {
        QrRecordEntity qrRecord = qrRecordRepository.findByIdWithPlants(recordId)
                .orElseThrow(() -> new NotFoundException("QR Record", recordId.toString()));

        return mapToResponse(qrRecord);
    }

    /**
     * Get QR record for scanning (public endpoint)
     */
    @Transactional(readOnly = true)
    public QrScanResponse getQrRecordForScan(UUID recordId) {
        QrRecordEntity qrRecord = qrRecordRepository.findByIdWithPlants(recordId)
                .orElseThrow(() -> new NotFoundException("QR Record", recordId.toString()));

        if (qrRecord.getStatus() != QrRecordStatus.ACTIVE) {
            throw new ForbiddenException("QR record is not active: " + recordId);
        }

        return mapToScanResponse(qrRecord);
    }

    /**
     * Get QR records created by a user
     */
    @Transactional(readOnly = true)
    public Page<QrRecordResponse> getQrRecordsByUser(UUID userId, Pageable pageable) {
        return qrRecordRepository.findByCreatedByUserId(userId, pageable)
                .map(this::mapToResponse);
    }

    /**
     * Get QR records by vendor ID
     */
    @Transactional(readOnly = true)
    public Page<QrRecordResponse> getQrRecordsByVendor(UUID vendorId, Pageable pageable) {
        return qrRecordRepository.findByVendorId(vendorId, pageable)
                .map(this::mapToResponse);
    }

    /**
     * Deactivate a QR record
     */
    @Transactional
    public void deactivateQrRecord(UUID recordId, UserEntity currentUser) {
        QrRecordEntity qrRecord = qrRecordRepository.findById(recordId)
                .orElseThrow(() -> new NotFoundException("QR Record", recordId.toString()));

        // Check ownership
        if (!qrRecord.getCreatedByUser().getId().equals(currentUser.getId())) {
            throw new ForbiddenException("You don't have permission to deactivate this QR record");
        }

        qrRecord.setStatus(QrRecordStatus.INACTIVE);
        qrRecordRepository.save(qrRecord);

        log.info("Deactivated QR record: {} by user: {}", recordId, currentUser.getId());
    }

    // ===== Private Helper Methods =====

    private VendorEntity findOrCreateVendorForUser(UserEntity user) {
        return vendorRepository.findByUserId(user.getId())
                .orElseGet(() -> {
                    VendorEntity newVendor = VendorEntity.builder()
                            .name(user.getName() != null ? user.getName() : "Vendor-" + user.getId().toString().substring(0, 8))
                            .user(user)
                            .contactPhone(user.getPhoneE164())
                            .contactEmail(user.getEmail())
                            .isActive(true)
                            .createdBy(user.getFirebaseUid())
                            .build();
                    return vendorRepository.save(newVendor);
                });
    }

    private void addPhotosToPlant(QrRecordPlantEntity plant, List<String> photoUrls) {
        int order = 0;
        for (String url : photoUrls) {
            VendorPhotoEntity photo = VendorPhotoEntity.builder()
                    .qrRecordPlant(plant)
                    .url(url)
                    .displayOrder(order++)
                    .build();
            vendorPhotoRepository.save(photo);
        }
    }

    private PlantCategory parseCategory(String category) {
        if (category == null || category.isBlank()) {
            return null;
        }
        try {
            return PlantCategory.valueOf(category.toUpperCase());
        } catch (IllegalArgumentException e) {
            log.warn("Invalid plant category: {}", category);
            return PlantCategory.OTHER;
        }
    }

    private PlantSize parseSize(String size) {
        if (size == null || size.isBlank()) {
            return null;
        }
        try {
            return PlantSize.valueOf(size.toUpperCase());
        } catch (IllegalArgumentException e) {
            log.warn("Invalid plant size: {}", size);
            return PlantSize.MEDIUM;
        }
    }

    private QrRecordResponse mapToResponse(QrRecordEntity qrRecord) {
        List<QrRecordPlantEntity> plants = qrRecordPlantRepository.findByQrRecordIdWithPhotos(qrRecord.getId());

        List<PlantInfo> plantInfos = plants.stream()
                .map(this::mapPlantToInfo)
                .collect(Collectors.toList());

        QrRecordResponse.QrRecordResponseBuilder builder = QrRecordResponse.builder()
                .recordId(qrRecord.getId())
                .type(qrRecord.getType().name())
                .status(qrRecord.getStatus().name())
                .qrUrl(qrRecord.getQrUrl())
                .qrPngUrl(qrRecord.getQrPngUrl())
                .plantCount(plants.size())
                .createdAt(qrRecord.getCreatedAt());

        if (qrRecord.getType() == QrRecordType.SINGLE && !plantInfos.isEmpty()) {
            builder.plant(plantInfos.get(0));
        } else {
            builder.batchName(qrRecord.getBatchName());
            builder.plants(plantInfos);
        }

        return builder.build();
    }

    private PlantInfo mapPlantToInfo(QrRecordPlantEntity plant) {
        List<PhotoInfo> photos = plant.getPhotos().stream()
                .map(p -> PhotoInfo.builder()
                        .id(p.getId())
                        .url(p.getUrl())
                        .thumbnailUrl(p.getThumbnailUrl())
                        .build())
                .collect(Collectors.toList());

        return PlantInfo.builder()
                .id(plant.getId())
                .name(plant.getPlantName())
                .category(plant.getCategory() != null ? plant.getCategory().name() : null)
                .size(plant.getSize() != null ? plant.getSize().name() : null)
                .description(plant.getDescription())
                .isPlanted(plant.getIsPlanted())
                .referencePhotos(photos)
                .build();
    }

    private QrScanResponse mapToScanResponse(QrRecordEntity qrRecord) {
        List<QrRecordPlantEntity> plants = qrRecordPlantRepository.findByQrRecordIdWithPhotos(qrRecord.getId());

        List<PlantScanInfo> plantInfos = plants.stream()
                .map(this::mapPlantToScanInfo)
                .collect(Collectors.toList());

        QrScanResponse.QrScanResponseBuilder builder = QrScanResponse.builder()
                .recordId(qrRecord.getId())
                .type(qrRecord.getType().name())
                .status(qrRecord.getStatus().name());

        if (qrRecord.getType() == QrRecordType.SINGLE && !plantInfos.isEmpty()) {
            builder.plant(plantInfos.get(0));
        } else {
            builder.batchName(qrRecord.getBatchName());
            builder.plants(plantInfos);
        }

        return builder.build();
    }

    private PlantScanInfo mapPlantToScanInfo(QrRecordPlantEntity plant) {
        List<PhotoScanInfo> photos = plant.getPhotos().stream()
                .map(p -> PhotoScanInfo.builder()
                        .url(p.getUrl())
                        .thumbnailUrl(p.getThumbnailUrl())
                        .build())
                .collect(Collectors.toList());

        return PlantScanInfo.builder()
                .id(plant.getId())
                .name(plant.getPlantName())
                .category(plant.getCategory() != null ? plant.getCategory().name() : null)
                .size(plant.getSize() != null ? plant.getSize().name() : null)
                .isPlanted(plant.getIsPlanted())
                .plantedAt(plant.getPlantedAt())
                .referencePhotos(photos)
                .build();
    }
}
