package com.mytree.common.util;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Map;
import java.util.TreeMap;

/**
 * Utility for determining Bangladesh district from GPS coordinates.
 * 
 * Uses approximate bounding boxes for each district.
 * For production accuracy, consider using a proper GIS database.
 */
@Component
public class DistrictUtil {

    /**
     * District bounding boxes (simplified)
     * Format: minLat, maxLat, minLng, maxLng
     */
    private static final Map<String, double[]> DISTRICT_BOUNDS = new TreeMap<>();

    static {
        // Dhaka Division
        DISTRICT_BOUNDS.put("Dhaka", new double[]{23.5, 24.0, 90.2, 90.6});
        DISTRICT_BOUNDS.put("Gazipur", new double[]{23.8, 24.2, 90.3, 90.6});
        DISTRICT_BOUNDS.put("Narayanganj", new double[]{23.5, 23.8, 90.4, 90.6});
        DISTRICT_BOUNDS.put("Tangail", new double[]{24.0, 24.6, 89.8, 90.2});
        DISTRICT_BOUNDS.put("Faridpur", new double[]{23.4, 23.8, 89.7, 90.1});
        DISTRICT_BOUNDS.put("Manikganj", new double[]{23.7, 24.1, 89.9, 90.3});
        DISTRICT_BOUNDS.put("Munshiganj", new double[]{23.4, 23.7, 90.4, 90.7});
        DISTRICT_BOUNDS.put("Rajbari", new double[]{23.5, 23.9, 89.5, 89.9});
        DISTRICT_BOUNDS.put("Madaripur", new double[]{23.0, 23.4, 90.0, 90.4});
        DISTRICT_BOUNDS.put("Gopalganj", new double[]{22.9, 23.3, 89.7, 90.1});
        DISTRICT_BOUNDS.put("Shariatpur", new double[]{23.1, 23.5, 90.2, 90.6});
        DISTRICT_BOUNDS.put("Kishoreganj", new double[]{24.2, 24.7, 90.6, 91.1});
        DISTRICT_BOUNDS.put("Netrokona", new double[]{24.6, 25.1, 90.5, 91.0});
        DISTRICT_BOUNDS.put("Mymensingh", new double[]{24.5, 25.0, 90.1, 90.6});
        DISTRICT_BOUNDS.put("Jamalpur", new double[]{24.7, 25.2, 89.8, 90.3});
        DISTRICT_BOUNDS.put("Sherpur", new double[]{24.9, 25.4, 90.0, 90.5});

        // Chittagong Division
        DISTRICT_BOUNDS.put("Chittagong", new double[]{22.1, 22.6, 91.6, 92.1});
        DISTRICT_BOUNDS.put("Cox's Bazar", new double[]{21.2, 21.6, 91.9, 92.2});
        DISTRICT_BOUNDS.put("Rangamati", new double[]{22.4, 23.0, 92.0, 92.5});
        DISTRICT_BOUNDS.put("Bandarban", new double[]{22.0, 22.5, 92.1, 92.5});
        DISTRICT_BOUNDS.put("Khagrachhari", new double[]{22.8, 23.3, 91.8, 92.2});
        DISTRICT_BOUNDS.put("Feni", new double[]{22.9, 23.3, 91.3, 91.7});
        DISTRICT_BOUNDS.put("Lakshmipur", new double[]{22.7, 23.1, 90.8, 91.2});
        DISTRICT_BOUNDS.put("Noakhali", new double[]{22.6, 23.0, 91.0, 91.4});
        DISTRICT_BOUNDS.put("Chandpur", new double[]{23.1, 23.5, 90.6, 91.0});
        DISTRICT_BOUNDS.put("Comilla", new double[]{23.2, 23.6, 91.0, 91.4});
        DISTRICT_BOUNDS.put("Brahmanbaria", new double[]{23.8, 24.2, 91.0, 91.4});

        // Rajshahi Division
        DISTRICT_BOUNDS.put("Rajshahi", new double[]{24.2, 24.6, 88.5, 88.8});
        DISTRICT_BOUNDS.put("Natore", new double[]{24.2, 24.6, 88.9, 89.3});
        DISTRICT_BOUNDS.put("Naogaon", new double[]{24.6, 25.1, 88.7, 89.2});
        DISTRICT_BOUNDS.put("Chapainawabganj", new double[]{24.4, 24.8, 88.1, 88.5});
        DISTRICT_BOUNDS.put("Pabna", new double[]{23.8, 24.2, 89.1, 89.5});
        DISTRICT_BOUNDS.put("Sirajganj", new double[]{24.2, 24.6, 89.5, 89.9});
        DISTRICT_BOUNDS.put("Bogura", new double[]{24.6, 25.1, 89.2, 89.7});
        DISTRICT_BOUNDS.put("Joypurhat", new double[]{24.9, 25.3, 89.0, 89.4});

        // Khulna Division
        DISTRICT_BOUNDS.put("Khulna", new double[]{22.7, 23.1, 89.4, 89.8});
        DISTRICT_BOUNDS.put("Jessore", new double[]{23.0, 23.4, 89.1, 89.5});
        DISTRICT_BOUNDS.put("Satkhira", new double[]{22.3, 22.7, 89.0, 89.4});
        DISTRICT_BOUNDS.put("Bagerhat", new double[]{22.4, 22.8, 89.7, 90.1});
        DISTRICT_BOUNDS.put("Kushtia", new double[]{23.8, 24.2, 88.9, 89.3});
        DISTRICT_BOUNDS.put("Meherpur", new double[]{23.7, 24.0, 88.6, 88.9});
        DISTRICT_BOUNDS.put("Chuadanga", new double[]{23.5, 23.9, 88.7, 89.1});
        DISTRICT_BOUNDS.put("Jhenaidah", new double[]{23.4, 23.8, 89.1, 89.5});
        DISTRICT_BOUNDS.put("Magura", new double[]{23.3, 23.7, 89.3, 89.7});
        DISTRICT_BOUNDS.put("Narail", new double[]{23.0, 23.3, 89.4, 89.7});

        // Sylhet Division
        DISTRICT_BOUNDS.put("Sylhet", new double[]{24.7, 25.1, 91.7, 92.1});
        DISTRICT_BOUNDS.put("Moulvibazar", new double[]{24.3, 24.7, 91.6, 92.0});
        DISTRICT_BOUNDS.put("Habiganj", new double[]{24.2, 24.6, 91.2, 91.6});
        DISTRICT_BOUNDS.put("Sunamganj", new double[]{24.8, 25.3, 91.2, 91.7});

        // Barisal Division
        DISTRICT_BOUNDS.put("Barisal", new double[]{22.6, 23.0, 90.3, 90.7});
        DISTRICT_BOUNDS.put("Patuakhali", new double[]{22.1, 22.5, 90.2, 90.6});
        DISTRICT_BOUNDS.put("Bhola", new double[]{22.4, 22.8, 90.6, 91.0});
        DISTRICT_BOUNDS.put("Jhalokati", new double[]{22.8, 23.1, 90.1, 90.4});
        DISTRICT_BOUNDS.put("Pirojpur", new double[]{22.4, 22.8, 89.8, 90.2});
        DISTRICT_BOUNDS.put("Barguna", new double[]{22.0, 22.4, 90.0, 90.4});

        // Rangpur Division
        DISTRICT_BOUNDS.put("Rangpur", new double[]{25.6, 26.0, 89.1, 89.5});
        DISTRICT_BOUNDS.put("Dinajpur", new double[]{25.4, 25.8, 88.5, 88.9});
        DISTRICT_BOUNDS.put("Gaibandha", new double[]{25.1, 25.5, 89.4, 89.8});
        DISTRICT_BOUNDS.put("Kurigram", new double[]{25.6, 26.1, 89.5, 89.9});
        DISTRICT_BOUNDS.put("Lalmonirhat", new double[]{25.8, 26.2, 89.2, 89.6});
        DISTRICT_BOUNDS.put("Nilphamari", new double[]{25.8, 26.2, 88.8, 89.2});
        DISTRICT_BOUNDS.put("Panchagarh", new double[]{26.2, 26.6, 88.4, 88.8});
        DISTRICT_BOUNDS.put("Thakurgaon", new double[]{25.9, 26.3, 88.3, 88.7});
    }

    /**
     * Get district name from GPS coordinates
     * 
     * @param latitude GPS latitude
     * @param longitude GPS longitude
     * @return District name or "Unknown" if not found
     */
    public String getDistrict(BigDecimal latitude, BigDecimal longitude) {
        double lat = latitude.doubleValue();
        double lng = longitude.doubleValue();

        for (Map.Entry<String, double[]> entry : DISTRICT_BOUNDS.entrySet()) {
            double[] bounds = entry.getValue();
            if (lat >= bounds[0] && lat <= bounds[1] && lng >= bounds[2] && lng <= bounds[3]) {
                return entry.getKey();
            }
        }

        return "Unknown";
    }

    /**
     * Check if coordinates are within Bangladesh bounds
     * 
     * @param latitude GPS latitude
     * @param longitude GPS longitude
     * @return true if within Bangladesh bounds
     */
    public static boolean isWithinBangladesh(BigDecimal latitude, BigDecimal longitude) {
        double lat = latitude.doubleValue();
        double lng = longitude.doubleValue();
        return lat >= 20.5 && lat <= 26.6 && lng >= 88.0 && lng <= 92.7;
    }
}