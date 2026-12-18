package com.crusha13.splitapp.exception;

import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

// We use 404 and 400 errors for requesting for trying to view resources that don't exist and field validation
// errors respectively, plus a global catch-all that returns 500, and keeps stack trace etc. internally logged
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {
    //We want to log internal server errors so we can see them without exposing sensitive info to the user
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ApiError> handleNotFound(NotFoundException ex) {
        HttpStatus status = HttpStatus.NOT_FOUND;
        ApiError body = new ApiError(status.value(), ex.getMessage(), null);

        return ResponseEntity.status(status).body(body);
    }

    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<ApiError> handleConflict(ConflictException ex) {
        HttpStatus status = HttpStatus.CONFLICT;
        ApiError body = new ApiError(status.value(), ex.getMessage(), null);

        return ResponseEntity.status(status).body(body);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleUnexpected(Exception ex) {
        HttpStatus status = HttpStatus.INTERNAL_SERVER_ERROR;
        ApiError body = new ApiError(status.value(), "Internal server error", null);

        log.error("Unhandled exception", ex);

        return ResponseEntity.status(status).body(body);
    }

    @Override
    protected @Nullable ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
                                                                            HttpHeaders headers,
                                                                            HttpStatusCode status,
                                                                            WebRequest request) {
        HttpStatus statusCode = HttpStatus.BAD_REQUEST;
        ApiError body = new ApiError(
                statusCode.value(),
                "Validation failed",

                // we use a lambda function to pass a FieldViolation record with arguments derived from ex field values
                ex.getBindingResult().getFieldErrors().stream()
                        .map(fieldError -> new ApiError
                                .FieldViolation(fieldError.getField(), fieldError.getDefaultMessage()))
                        .toList()
        );

        return ResponseEntity.status(statusCode).body(body);
    }

    @Override
    protected @Nullable ResponseEntity<Object> handleExceptionInternal(Exception ex,
                                                                       @Nullable Object body,
                                                                       HttpHeaders headers,
                                                                       HttpStatusCode statusCode,
                                                                       WebRequest request) {
        HttpStatus httpStatus = HttpStatus.resolve(statusCode.value());
        ApiError apiBody = new ApiError(
                statusCode.value(),
                httpStatus!= null ? httpStatus.getReasonPhrase() : "Unexpected error",
                null
        );

        return ResponseEntity.status(statusCode).headers(headers).body(apiBody);
    }
}
