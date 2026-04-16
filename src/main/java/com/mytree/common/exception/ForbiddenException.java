package com.mytree.common.exception;

import org.springframework.http.HttpStatus;

/**
 * Exception thrown when access to a resource is forbidden
 * 
 * @author MyTree Team
 */
public class ForbiddenException extends MyTreeException {
    
    public ForbiddenException(String message) {
        super("FORBIDDEN", message, HttpStatus.FORBIDDEN);
    }
    
    public ForbiddenException(String requiredRole, String currentRole) {
        super("FORBIDDEN", 
              "Access denied. Required role: " + requiredRole + ", Current role: " + currentRole, 
              HttpStatus.FORBIDDEN);
    }
}
