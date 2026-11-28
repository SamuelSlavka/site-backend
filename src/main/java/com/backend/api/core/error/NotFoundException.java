package com.backend.api.core.error;

/**
 * Unchecked so that Spring's {@code @Transactional} rolls back on it by default.
 */
public class NotFoundException extends RuntimeException {
    public NotFoundException(String message) {
        super(message);
    }
}
