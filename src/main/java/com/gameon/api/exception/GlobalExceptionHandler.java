package com.gameon.api.exception;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    // common problem detail property names
    public static final String PROBLEM_DETAIL_ERRORS = "errors";
    public static final String PROBLEM_DETAIL_TIMESTAMP = "timestamp";
    public static final String PROBLEM_DETAIL_PARAMETER = "parameter";
    public static final String PROBLEM_DETAIL_PROVIDED_VALUE = "providedValue";
    public static final String PROBLEM_DETAIL_EXPECTED_TYPE = "expectedType";

    // *************************************************
    // exception handlers for built-in/common exceptions
    // *************************************************

    /**
     * Global error handler for Jkarta validation errors.
     *
     * @param ex: exception to handle
     * @return ProblemDetail: error details in RFC 7807 problem detail format
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidationErrors(MethodArgumentNotValidException ex) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                ErrorTypes.VALIDATION_ERROR.getDescription()
        );

        problemDetail.setType(ErrorTypes.VALIDATION_ERROR.getUri());
        problemDetail.setTitle(ErrorTypes.VALIDATION_ERROR.getTitle());

        Map<String, String> errors = new HashMap<>();

        ex.getBindingResult().getAllErrors().forEach(error -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });

        problemDetail.setProperty(PROBLEM_DETAIL_ERRORS, errors);
        problemDetail.setProperty(PROBLEM_DETAIL_TIMESTAMP, LocalDateTime.now());

        return problemDetail;
    }

    // parameters not found exception
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ProblemDetail handleMissingServletRequestParameterException(MissingServletRequestParameterException ex) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                ErrorTypes.PARAMETER_NOT_FOUND.getDescription()
        );

        problemDetail.setType(ErrorTypes.PARAMETER_NOT_FOUND.getUri());
        problemDetail.setTitle(ErrorTypes.PARAMETER_NOT_FOUND.getTitle());

        problemDetail.setProperty(PROBLEM_DETAIL_TIMESTAMP, LocalDateTime.now());
        problemDetail.setProperty(PROBLEM_DETAIL_PARAMETER, ex.getParameterName());

        return problemDetail;
    }

    // handles type mismatch exceptions for controller parameters
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ProblemDetail handleMethodArgumentTypeMismatchException(MethodArgumentTypeMismatchException ex) {
        log.warn("Type mismatch for parameter '{}': provided value '{}', expected type '{}'",
                ex.getName(), ex.getValue(), ex.getRequiredType());

        String detail;
        Map<String, Object> additionalProperties = new HashMap<>();

        Class<?> requiredType = ex.getRequiredType();

        // Special handling for Enum types
        if (requiredType != null && requiredType.isEnum()) {
            String validValues = Arrays.stream(requiredType.getEnumConstants())
                    .map(Object::toString)
                    .collect(Collectors.joining(", "));

            detail = String.format(
                    "Invalid value '%s' for parameter '%s'. Valid values are: [%s]",
                    ex.getValue(), ex.getName(), validValues
            );

            additionalProperties.put("validValues", Arrays.stream(requiredType.getEnumConstants())
                    .map(Object::toString)
                    .toArray(String[]::new));
        } else {
            detail = String.format(
                    "Invalid value '%s' for parameter '%s'. Expected type: %s",
                    ex.getValue(), ex.getName(),
                    requiredType != null ? requiredType.getSimpleName() : "unknown"
            );
        }

        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                detail
        );

        problemDetail.setType(ErrorTypes.INVALID_PARAMETER_TYPE.getUri());
        problemDetail.setTitle(ErrorTypes.INVALID_PARAMETER_TYPE.getTitle());
        problemDetail.setProperty(PROBLEM_DETAIL_TIMESTAMP, LocalDateTime.now());
        problemDetail.setProperty(PROBLEM_DETAIL_PARAMETER, ex.getName());
        problemDetail.setProperty(PROBLEM_DETAIL_PROVIDED_VALUE, ex.getValue());
        problemDetail.setProperty(PROBLEM_DETAIL_EXPECTED_TYPE,
                requiredType != null ? requiredType.getSimpleName() : "unknown");

        // Add additional properties (like validValues for enums)
        additionalProperties.forEach(problemDetail::setProperty);

        return problemDetail;
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ProblemDetail handleConstraintViolationException(ConstraintViolationException ex) {
        log.warn("Constraint violation: {}", ex.getMessage());

        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                ErrorTypes.VALIDATION_ERROR.getDescription()
        );

        problemDetail.setType(ErrorTypes.VALIDATION_ERROR.getUri());
        problemDetail.setTitle(ErrorTypes.VALIDATION_ERROR.getTitle());

        // Extract violations and convert to map
        Map<String, String> errors = ex.getConstraintViolations().stream()
                .collect(Collectors.toMap(
                        violation -> extractParameterName(violation),
                        ConstraintViolation::getMessage,
                        (existing, replacement) -> existing // In case of duplicate keys
                ));

        problemDetail.setProperty("errors", errors);
        problemDetail.setProperty("timestamp", LocalDateTime.now());

        return problemDetail;
    }


    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    public ProblemDetail handleOptimisticLockingException(ObjectOptimisticLockingFailureException ex) {
        return createProblemDetail(
                ErrorTypes.CONFLICT,
                HttpStatus.CONFLICT,
                "Concurrent modification detected. Please refresh and try again.");
    }

    // ****************************************
    // exception handlers for custom exceptions
    // ****************************************

    @ExceptionHandler(ResourceAlreadyExistsException.class)
    public ProblemDetail handleResourceAlreadyExistsException(ResourceAlreadyExistsException ex) {
        return createProblemDetail(ErrorTypes.CONFLICT, HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ProblemDetail handleResourceNotFoundException(ResourceNotFoundException ex) {
        return createProblemDetail(ErrorTypes.RESOURCE_NOT_FOUND, HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail handleDataIntegrityViolationException(DataIntegrityViolationException ex) {
        return createProblemDetail(ErrorTypes.DATA_INTEGRITY_VIOLATION, HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    // factory method to create ProblemDetail objects using ErrorTypes
    private ProblemDetail createProblemDetail(
            ErrorTypes errorType,
            HttpStatus status,
            String detail) {

        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(status, detail);
        problemDetail.setType(errorType.getUri());
        problemDetail.setTitle(errorType.getTitle());
        problemDetail.setProperty(PROBLEM_DETAIL_TIMESTAMP, LocalDateTime.now());

        return problemDetail;
    }

    private String extractParameterName(ConstraintViolation<?> violation) {
        String propertyPath = violation.getPropertyPath().toString();

        // Extract parameter name after the last dot
        int lastDotIndex = propertyPath.lastIndexOf('.');

        return lastDotIndex >= 0 ? propertyPath.substring(lastDotIndex + 1) : propertyPath;
    }


}
