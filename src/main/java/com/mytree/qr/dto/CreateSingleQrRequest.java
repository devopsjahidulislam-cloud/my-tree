package com.mytree.qr.dto;

import com.mytree.qr.entity.PlantCategory;
import com.mytree.qr.entity.PlantSize;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Request DTO for creating a single QR code
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateSingleQrRequest {

    /**
     * Plant name (e.g., "Mango Tree")
     */
    @NotBlank(message = "Plant name is required")
    @Size(max = 255, message = "Plant name must not exceed 255 characters")
    private String plantName;

    /**
     * Plant category
     */
    private PlantCategory category;

    /**
     * Plant size
     */
    private PlantSize size;

    /**
     * Optional description
     */
    @Size(max = 1000, message = "Description must not exceed 1000 characters")
    private String description;

    /**
     * Reference photo URLs (uploaded separately)
     */
    private List<String> referencePhotos;
}
