package com.gameon.api.exception;

public final class ResourceNotFoundException extends GameOnException {
    public ResourceNotFoundException(String message) {
        super(message, ErrorTypes.RESOURCE_NOT_FOUND);
    }
}
