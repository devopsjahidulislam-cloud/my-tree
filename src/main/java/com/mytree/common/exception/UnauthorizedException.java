package com.mytree.common.exception;

import org.springframework.http.HttpStatus;

/**
 * Exception thrown when authentication fails
 * 
 * @author MyTree Team
 */
public class UnauthorizedException extends MyTreeException {
    
    public UnauthorizedException(String message) {
        super("UNAUTHORIZED", message, HttpStatus.UNAUTHORIZED);
    }
    
    public UnauthorizedException() {
        super("UNAUTHORIZED", "Invalid or expired authentication token", HttpStatus.UNAUTHORIZED);
    }
}
