package com.gameon.api.exception;


public final class ResourceAlreadyExistsException extends GameOnException {
    public ResourceAlreadyExistsException(String message) {
        super(message, ErrorTypes.CONFLICT);
    }
}
