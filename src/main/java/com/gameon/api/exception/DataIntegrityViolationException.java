package com.gameon.api.exception;

public final class DataIntegrityViolationException extends GameOnException {
    public DataIntegrityViolationException(String message, Throwable cause, ErrorTypes errorType) {
        super(message, cause, errorType);
    }
}
