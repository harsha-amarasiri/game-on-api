package com.gameon.api.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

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

        problemDetail.setProperty("errors", errors);
        problemDetail.setProperty("timestamp", LocalDateTime.now());

        return problemDetail;
    }

    @ExceptionHandler(ResourceAlreadyExistsException.class)
    public ProblemDetail handleGameAlreadyExistsException(ResourceAlreadyExistsException ex) {
        return createProblemDetail(ErrorTypes.CONFLICT, HttpStatus.CONFLICT, ex.getMessage());
    }

    // factory method to create ProblemDetail objects using ErrorTypes
    private ProblemDetail createProblemDetail(
            ErrorTypes errorType,
            HttpStatus status,
            String detail) {

        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(status, detail);
        problemDetail.setType(errorType.getUri());
        problemDetail.setTitle(errorType.getTitle());
        problemDetail.setProperty("timestamp", LocalDateTime.now());

        return problemDetail;
    }


}
