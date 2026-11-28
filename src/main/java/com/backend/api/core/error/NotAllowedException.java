package com.backend.api.core.error;

/**
 * Unchecked so that Spring's {@code @Transactional} rolls back on it by default.
 */
public class NotAllowedException extends RuntimeException {
    public NotAllowedException(String message) {
        super(message);
    }
}
