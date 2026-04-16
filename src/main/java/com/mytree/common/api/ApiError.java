package com.mytree.common.api;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.Map;

/**
 * API Error Response Structure
 * 
 * Error format:
 * - code: Error code (e.g., "NOT_FOUND", "VALIDATION_ERROR")
 * - message: Human-readable error message
 * - details: Optional additional error details
 * 
 * @author MyTree Team
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiError {

    private String code;
    private String message;
    private Map<String, Object> details;

    // Default constructor
    public ApiError() {}

    // Constructor with code and message
    public ApiError(String code, String message) {
        this.code = code;
        this.message = message;
    }

    // Constructor with all fields
    public ApiError(String code, String message, Map<String, Object> details) {
        this.code = code;
        this.message = message;
        this.details = details;
    }

    /**
     * Factory method - create error with code and message
     */
    public static ApiError of(String code, String message) {
        return new ApiError(code, message);
    }

    /**
     * Factory method - create error with details
     */
    public static ApiError of(String code, String message, Map<String, Object> details) {
        return new ApiError(code, message, details);
    }

    // Common error codes as constants
    public static final String VALIDATION_ERROR = "VALIDATION_ERROR";
    public static final String NOT_FOUND = "NOT_FOUND";
    public static final String UNAUTHORIZED = "UNAUTHORIZED";
    public static final String FORBIDDEN = "FORBIDDEN";
    public static final String CONFLICT = "CONFLICT";
    public static final String RATE_LIMITED = "RATE_LIMITED";
    public static final String INTERNAL_ERROR = "INTERNAL_ERROR";

    // Getters and Setters
    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Map<String, Object> getDetails() {
        return details;
    }

    public void setDetails(Map<String, Object> details) {
        this.details = details;
    }
}
