package com.backend.api.core.error;

/**
 * Unchecked so that Spring's {@code @Transactional} rolls back on it by default.
 */
public class ForbiddenException extends RuntimeException {
    public ForbiddenException(String message) {
        super(message);
    }
}
