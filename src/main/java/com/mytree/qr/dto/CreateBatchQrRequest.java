package com.mytree.qr.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Request DTO for creating a batch QR code
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateBatchQrRequest {

    /**
     * Batch name for identification
     */
    @NotBlank(message = "Batch name is required")
    @Size(max = 255, message = "Batch name must not exceed 255 characters")
    private String batchName;

    /**
     * List of plants in this batch
     */
    @NotEmpty(message = "At least one plant is required")
    @Valid
    private List<BatchPlantItem> plants;

    /**
     * Single plant item within a batch
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BatchPlantItem {
        
        @NotBlank(message = "Plant name is required")
        @Size(max = 255, message = "Plant name must not exceed 255 characters")
        private String plantName;

        private String category;  // Will be parsed to PlantCategory
        
        private String size;  // Will be parsed to PlantSize

        @Size(max = 1000, message = "Description must not exceed 1000 characters")
        private String description;

        private List<String> referencePhotos;
    }
}
