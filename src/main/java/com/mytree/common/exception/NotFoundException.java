package com.mytree.common.exception;

import org.springframework.http.HttpStatus;

/**
 * Exception thrown when a requested resource is not found
 * 
 * @author MyTree Team
 */
public class NotFoundException extends MyTreeException {
    
    public NotFoundException(String message) {
        super("NOT_FOUND", message, HttpStatus.NOT_FOUND);
    }
    
    public NotFoundException(String resourceType, String identifier) {
        super("NOT_FOUND", resourceType + " not found with identifier: " + identifier, HttpStatus.NOT_FOUND);
    }
}
