package com.gameon.api.exception;

public class GameOnException extends RuntimeException {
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
