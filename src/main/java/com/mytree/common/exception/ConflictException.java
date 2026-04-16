package com.mytree.common.exception;

import org.springframework.http.HttpStatus;

/**
 * Exception thrown when there's a conflict (e.g., duplicate submission)
 * 
 * @author MyTree Team
 */
public class ConflictException extends MyTreeException {
    
    private String existingResourceId;
    
    public ConflictException(String message) {
        super("CONFLICT", message, HttpStatus.CONFLICT);
    }
    
    public ConflictException(String message, String existingResourceId) {
        super("CONFLICT", message, HttpStatus.CONFLICT);
        this.existingResourceId = existingResourceId;
    }
    
    public String getExistingResourceId() {
        return existingResourceId;
    }
}
