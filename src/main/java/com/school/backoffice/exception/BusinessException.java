package com.school.backoffice.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class BusinessException extends RuntimeException {
    private final HttpStatus status;
    private final String errorCode;
    private final Object details;

    public BusinessException(String message, HttpStatus status, String errorCode) {
        super(message);
        this.status = status;
        this.errorCode = errorCode;
        this.details = null;
    }

    public BusinessException(String message, HttpStatus status, String errorCode, Object details) {
        super(message);
        this.status = status;
        this.errorCode = errorCode;
        this.details = details;
    }

    public static BusinessException notFound(String entity, Object id) {
        return new BusinessException(entity + " not found with id: " + id, HttpStatus.NOT_FOUND, "NOT_FOUND");
    }

    public static BusinessException alreadyExists(String entity, String field, Object value) {
        return new BusinessException(entity + " already exists with " + field + ": " + value, HttpStatus.CONFLICT, "ALREADY_EXISTS");
    }

    public static BusinessException invalidState(String message) {
        return new BusinessException(message, HttpStatus.CONFLICT, "INVALID_STATE");
    }

    public static BusinessException validationFailed(String message) {
        return new BusinessException(message, HttpStatus.BAD_REQUEST, "VALIDATION_FAILED");
    }

    public static BusinessException unauthorized(String message) {
        return new BusinessException(message, HttpStatus.UNAUTHORIZED, "UNAUTHORIZED");
    }

    public static BusinessException forbidden(String message) {
        return new BusinessException(message, HttpStatus.FORBIDDEN, "FORBIDDEN");
    }
}
