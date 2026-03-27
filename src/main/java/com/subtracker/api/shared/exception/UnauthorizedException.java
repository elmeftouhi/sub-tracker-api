package com.subtracker.api.shared.exception;

import org.springframework.http.HttpStatus;

/**
 * Exception thrown when authentication fails or is missing.
 */
public class UnauthorizedException extends BaseException {

    private static final String ERROR_CODE = "UNAUTHORIZED";

    public UnauthorizedException(String message) {
        super(message, HttpStatus.UNAUTHORIZED, ERROR_CODE);
    }

    public UnauthorizedException() {
        super("Authentication required", HttpStatus.UNAUTHORIZED, ERROR_CODE);
    }
}
