package com.example.remediaStats.common.exception;

public class ValidationException extends ApiException {
    public ValidationException(String message) {
        super(message, 400, "VALIDATION_ERROR");
    }

    public ValidationException(String fieldName, String message) {
        super(String.format("Validare eșuată pentru câmpul '%s': %s", fieldName, message), 400, "VALIDATION_ERROR");
    }
}
