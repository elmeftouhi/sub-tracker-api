package com.subtracker.api.shared.exception;

import org.springframework.http.HttpStatus;

/**
 * Exception thrown when a business rule is violated.
 */
public class BusinessException extends BaseException {

    private static final String ERROR_CODE = "BUSINESS_ERROR";

    public BusinessException(String message) {
        super(message, HttpStatus.UNPROCESSABLE_ENTITY, ERROR_CODE);
    }

    public BusinessException(String message, String errorCode) {
        super(message, HttpStatus.UNPROCESSABLE_ENTITY, errorCode);
    }
}
