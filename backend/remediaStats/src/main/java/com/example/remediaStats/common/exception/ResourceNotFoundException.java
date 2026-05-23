package com.example.remediaStats.common.exception;

public class ResourceNotFoundException extends ApiException {
    public ResourceNotFoundException(String message) {
        super(message, 404, "RESOURCE_NOT_FOUND");
    }

    public ResourceNotFoundException(String resourceName, Long id) {
        super(String.format("%s cu ID %d nu a fost găsit", resourceName, id), 404, "RESOURCE_NOT_FOUND");
    }
}
