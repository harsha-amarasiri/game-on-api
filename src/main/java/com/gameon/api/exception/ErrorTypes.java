package com.gameon.api.exception;

import lombok.Getter;

import java.net.URI;

@Getter
public enum ErrorTypes {

    VALIDATION_ERROR(
            "validation-error",
            "Validation Error",
            "Request validation failed for one or more fields. See the 'errors' array for more details"
    ),

    PARAMETER_NOT_FOUND(
            "parameter-not-found",
            "Parameter Not Found",
            "The required parameter was not found in the request"
    ),

    INVALID_PARAMETER_TYPE(
            "invalid-parameter-type",
            "Invalid Parameter Type",
            "The provided value for a parameter was not the expected type"
    ),

    DATA_INTEGRITY_VIOLATION(
            "data-integrity-violation",
            "Data Integrity Violation",
            "A data integrity violation occurred while processing the request"
    ),

    RESOURCE_NOT_FOUND(
            "resource-not-found",
            "Resource Not Found",
            "The requested resource does not exist"
    ),

    CONFLICT(
            "conflict",
            "Conflict",
            "A conflict occurred with the current state of the resource"
    ),

    INTERNAL_ERROR(
            "internal-error",
            "Internal Server Error",
            "An unexpected error occurred while processing the request"
    ),

    UNAUTHORIZED(
            "unauthorized",
            "Unauthorized",
            "Authentication is required to access this resource"
    ),

    FORBIDDEN(
            "forbidden",
            "Forbidden",
            "You do not have permission to access this resource"
    ),

    BAD_REQUEST(
            "bad-request",
            "Bad Request",
            "The request could not be understood or was missing required parameters"
    );

    private static final String BASE_URL = "https://api.gameon.com/errors";

    private final String path;
    private final String title;
    private final String description;
    private final URI uri;

    ErrorTypes(String path, String title, String description) {
        this.path = path;
        this.title = title;
        this.description = description;
        this.uri = URI.create(BASE_URL + "/" + path);
    }

}