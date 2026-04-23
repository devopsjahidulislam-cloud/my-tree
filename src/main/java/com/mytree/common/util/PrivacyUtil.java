package com.mytree.common.util;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Random;

/**
 * Utility for privacy-related operations.
 * 
 * Blurs GPS coordinates to protect planter privacy.
 * Public users see approximate location, owners see exact.
 */
@Component
public class PrivacyUtil {

    @Value("${mytree.privacy.gps-blur-meters:500}")
    private int blurMeters;

    private static final Random random = new Random();

    /**
     * Blur GPS coordinates for privacy
     * 
     * @param latitude Original latitude
     * @param longitude Original longitude
     * @return Blurred coordinates
     */
    public BigDecimal[] blurCoordinates(BigDecimal latitude, BigDecimal longitude) {
        // Convert blur meters to degrees (approximate)
        // 1 degree latitude ≈ 111,000 meters
        // 1 degree longitude ≈ 111,000 * cos(latitude) meters
        double blurDegrees = blurMeters / 111000.0;

        double lat = latitude.doubleValue() + (random.nextDouble() - 0.5) * 2 * blurDegrees;
        double lng = longitude.doubleValue() + (random.nextDouble() - 0.5) * 2 * blurDegrees / Math.cos(Math.toRadians(latitude.doubleValue()));

        return new BigDecimal[]{
            new BigDecimal(lat).setScale(6, RoundingMode.HALF_UP),
            new BigDecimal(lng).setScale(6, RoundingMode.HALF_UP)
        };
    }

    /**
     * Check if user should see exact coordinates
     * 
     * @param isOwner Whether the user is the owner
     * @param isVerified Whether the tree is verified
     * @return true if exact coordinates should be shown
     */
    public boolean shouldShowExactCoordinates(boolean isOwner, boolean isVerified) {
        return isOwner || isVerified;
    }

    /**
     * Get blur radius in meters
     */
    public int getBlurMeters() {
        return blurMeters;
    }
}