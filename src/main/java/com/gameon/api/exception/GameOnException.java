package com.gameon.api.exception;

public abstract sealed class GameOnException extends RuntimeException permits DataIntegrityViolationException, ResourceAlreadyExistsException, ResourceNotFoundException {
    private final ErrorTypes errorType;

    protected GameOnException(String message, ErrorTypes errorType) {
        super(message);
        this.errorType = errorType;
    }

    protected GameOnException(String message, Throwable cause, ErrorTypes errorType) {
        super(message, cause);
        this.errorType = errorType;
    }

}
