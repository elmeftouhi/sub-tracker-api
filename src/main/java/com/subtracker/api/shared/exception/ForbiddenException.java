package com.subtracker.api.shared.exception;

import org.springframework.http.HttpStatus;

/**
 * Exception thrown when access to a resource is forbidden.
 */
public class ForbiddenException extends BaseException {

    private static final String ERROR_CODE = "FORBIDDEN";

    public ForbiddenException(String message) {
        super(message, HttpStatus.FORBIDDEN, ERROR_CODE);
    }

    public ForbiddenException() {
        super("Access denied", HttpStatus.FORBIDDEN, ERROR_CODE);
    }
}
