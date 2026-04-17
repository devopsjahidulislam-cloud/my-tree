package com.mytree.common.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

/**
 * Centralized Error Code Definitions
 * 
 * All application error codes are defined here with:
 * - Unique code for client identification
 * - HTTP status for response
 * - Default message
 * 
 * Naming Convention:
 * - AUTH_*: Authentication related errors
 * - USER_*: User management errors
 * - VALIDATION_*: Input validation errors
 * - QR_*: QR code related errors
 * - PLANTING_*: Tree planting errors
 * - VERIFICATION_*: AI verification errors
 * - MEDIA_*: File upload/storage errors
 * - SYSTEM_*: Internal system errors
 * 
 * @author MyTree Team
 * @since 1.0.0
 */
@Getter
@RequiredArgsConstructor
public enum ErrorCode {

    // ============================================
    // Authentication Errors (AUTH_*)
    // ============================================
    AUTH_TOKEN_MISSING("AUTH_001", HttpStatus.UNAUTHORIZED, "Authentication token is required"),
    AUTH_TOKEN_INVALID("AUTH_002", HttpStatus.UNAUTHORIZED, "Invalid authentication token"),
    AUTH_TOKEN_EXPIRED("AUTH_003", HttpStatus.UNAUTHORIZED, "Authentication token has expired"),
    AUTH_INSUFFICIENT_PERMISSION("AUTH_004", HttpStatus.FORBIDDEN, "Insufficient permissions for this operation"),
    AUTH_ACCOUNT_DISABLED("AUTH_005", HttpStatus.FORBIDDEN, "Account has been disabled"),
    AUTH_SESSION_INVALID("AUTH_006", HttpStatus.UNAUTHORIZED, "Session is invalid or expired"),

    // ============================================
    // User Errors (USER_*)
    // ============================================
    USER_NOT_FOUND("USER_001", HttpStatus.NOT_FOUND, "User not found"),
    USER_ALREADY_EXISTS("USER_002", HttpStatus.CONFLICT, "User already exists"),
    USER_PROFILE_UPDATE_FAILED("USER_003", HttpStatus.BAD_REQUEST, "Failed to update user profile"),
    USER_ROLE_INVALID("USER_004", HttpStatus.BAD_REQUEST, "Invalid user role"),
    USER_PHONE_INVALID("USER_005", HttpStatus.BAD_REQUEST, "Invalid phone number format"),
    USER_INACTIVE("USER_006", HttpStatus.FORBIDDEN, "User account is inactive"),

    // ============================================
    // Validation Errors (VALIDATION_*)
    // ============================================
    VALIDATION_ERROR("VALIDATION_001", HttpStatus.BAD_REQUEST, "Request validation failed"),
    VALIDATION_MISSING_FIELD("VALIDATION_002", HttpStatus.BAD_REQUEST, "Required field is missing"),
    VALIDATION_INVALID_FORMAT("VALIDATION_003", HttpStatus.BAD_REQUEST, "Invalid field format"),
    VALIDATION_VALUE_OUT_OF_RANGE("VALIDATION_004", HttpStatus.BAD_REQUEST, "Value is out of acceptable range"),
    VALIDATION_INVALID_JSON("VALIDATION_005", HttpStatus.BAD_REQUEST, "Invalid JSON in request body"),

    // ============================================
    // QR Code Errors (QR_*)
    // ============================================
    QR_NOT_FOUND("QR_001", HttpStatus.NOT_FOUND, "QR record not found"),
    QR_ALREADY_USED("QR_002", HttpStatus.CONFLICT, "QR code has already been used"),
    QR_EXPIRED("QR_003", HttpStatus.GONE, "QR code has expired"),
    QR_INVALID("QR_004", HttpStatus.BAD_REQUEST, "Invalid QR code format"),
    QR_GENERATION_FAILED("QR_005", HttpStatus.INTERNAL_SERVER_ERROR, "Failed to generate QR code"),
    QR_BATCH_TOO_LARGE("QR_006", HttpStatus.BAD_REQUEST, "Batch size exceeds maximum limit"),
    QR_INACTIVE("QR_007", HttpStatus.GONE, "QR code is inactive"),

    // ============================================
    // Planting Errors (PLANTING_*)
    // ============================================
    PLANTING_NOT_FOUND("PLANTING_001", HttpStatus.NOT_FOUND, "Tree planting record not found"),
    PLANTING_DUPLICATE("PLANTING_002", HttpStatus.CONFLICT, "Duplicate planting submission"),
    PLANTING_GPS_INVALID("PLANTING_003", HttpStatus.BAD_REQUEST, "Invalid GPS coordinates"),
    PLANTING_GPS_OUT_OF_BOUNDS("PLANTING_004", HttpStatus.BAD_REQUEST, "GPS coordinates outside allowed area"),
    PLANTING_PHOTO_REQUIRED("PLANTING_005", HttpStatus.BAD_REQUEST, "At least one photo is required"),
    PLANTING_SUBMISSION_FAILED("PLANTING_006", HttpStatus.INTERNAL_SERVER_ERROR, "Failed to submit planting"),
    PLANTING_ALREADY_VERIFIED("PLANTING_007", HttpStatus.CONFLICT, "Planting already verified"),
    PLANTING_ACCESS_DENIED("PLANTING_008", HttpStatus.FORBIDDEN, "Access denied to this planting record"),

    // ============================================
    // Verification Errors (VERIFICATION_*)
    // ============================================
    VERIFICATION_PENDING("VERIFICATION_001", HttpStatus.ACCEPTED, "Verification is pending"),
    VERIFICATION_FAILED("VERIFICATION_002", HttpStatus.INTERNAL_SERVER_ERROR, "Verification process failed"),
    VERIFICATION_AI_UNAVAILABLE("VERIFICATION_003", HttpStatus.SERVICE_UNAVAILABLE, "AI verification service unavailable"),
    VERIFICATION_REJECTED("VERIFICATION_004", HttpStatus.UNPROCESSABLE_ENTITY, "Verification was rejected"),
    VERIFICATION_ALREADY_REVIEWED("VERIFICATION_005", HttpStatus.CONFLICT, "Already reviewed by admin"),

    // ============================================
    // Media/Storage Errors (MEDIA_*)
    // ============================================
    MEDIA_UPLOAD_FAILED("MEDIA_001", HttpStatus.INTERNAL_SERVER_ERROR, "File upload failed"),
    MEDIA_FILE_TOO_LARGE("MEDIA_002", HttpStatus.PAYLOAD_TOO_LARGE, "File size exceeds limit"),
    MEDIA_INVALID_TYPE("MEDIA_003", HttpStatus.BAD_REQUEST, "Invalid file type"),
    MEDIA_NOT_FOUND("MEDIA_004", HttpStatus.NOT_FOUND, "Media file not found"),
    MEDIA_STORAGE_ERROR("MEDIA_005", HttpStatus.INTERNAL_SERVER_ERROR, "Storage service error"),

    // ============================================
    // Vendor Errors (VENDOR_*)
    // ============================================
    VENDOR_NOT_FOUND("VENDOR_001", HttpStatus.NOT_FOUND, "Vendor not found"),
    VENDOR_INACTIVE("VENDOR_002", HttpStatus.FORBIDDEN, "Vendor account is inactive"),
    VENDOR_ALREADY_EXISTS("VENDOR_003", HttpStatus.CONFLICT, "Vendor already exists"),

    // ============================================
    // Rate Limit Errors (RATE_*)
    // ============================================
    RATE_LIMIT_EXCEEDED("RATE_001", HttpStatus.TOO_MANY_REQUESTS, "Rate limit exceeded"),

    // ============================================
    // System Errors (SYSTEM_*)
    // ============================================
    SYSTEM_INTERNAL_ERROR("SYSTEM_001", HttpStatus.INTERNAL_SERVER_ERROR, "Internal server error"),
    SYSTEM_SERVICE_UNAVAILABLE("SYSTEM_002", HttpStatus.SERVICE_UNAVAILABLE, "Service temporarily unavailable"),
    SYSTEM_DATABASE_ERROR("SYSTEM_003", HttpStatus.INTERNAL_SERVER_ERROR, "Database operation failed"),
    SYSTEM_EXTERNAL_SERVICE_ERROR("SYSTEM_004", HttpStatus.BAD_GATEWAY, "External service error"),
    SYSTEM_TIMEOUT("SYSTEM_005", HttpStatus.GATEWAY_TIMEOUT, "Operation timed out"),
    SYSTEM_MAINTENANCE("SYSTEM_006", HttpStatus.SERVICE_UNAVAILABLE, "System under maintenance"),

    // ============================================
    // Resource Errors (RESOURCE_*)
    // ============================================
    RESOURCE_NOT_FOUND("RESOURCE_001", HttpStatus.NOT_FOUND, "Requested resource not found"),
    RESOURCE_CONFLICT("RESOURCE_002", HttpStatus.CONFLICT, "Resource conflict"),
    RESOURCE_GONE("RESOURCE_003", HttpStatus.GONE, "Resource no longer available");

    private final String code;
    private final HttpStatus httpStatus;
    private final String defaultMessage;

    /**
     * Get error code with custom message
     */
    public String getCodeWithMessage(String customMessage) {
        return code + ": " + (customMessage != null ? customMessage : defaultMessage);
    }

    /**
     * Create an exception from this error code
     */
    public MyTreeException toException() {
        return new MyTreeException(code, defaultMessage, httpStatus);
    }

    /**
     * Create an exception from this error code with custom message
     */
    public MyTreeException toException(String customMessage) {
        return new MyTreeException(code, customMessage, httpStatus);
    }

    /**
     * Create an exception with formatted message
     */
    public MyTreeException toException(String format, Object... args) {
        return new MyTreeException(code, String.format(format, args), httpStatus);
    }
}
