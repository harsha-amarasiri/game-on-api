package com.gameon.api.exception;

public class ResourceNotFoundException extends GameOnException {
    public ResourceNotFoundException(String message) {
        super(message, ErrorTypes.RESOURCE_NOT_FOUND);
    }
}
