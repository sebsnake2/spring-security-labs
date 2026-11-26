package com.example.lab1.integration.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;

@RestControllerAdvice
public class IntegrationExceptionHandler {

    @ExceptionHandler(TaskProcessingNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(
            TaskProcessingNotFoundException ex
    ) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(new ErrorResponse(
                        404,
                        "NOT_FOUND",
                        ex.getMessage(),
                        Instant.now()
                ));
    }

    @ExceptionHandler(SchedulerServiceUnavailableException.class)
    public ResponseEntity<ErrorResponse> handleUnavailable(
            SchedulerServiceUnavailableException ex
    ) {
        return ResponseEntity
                .status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(new ErrorResponse(
                        503,
                        "SERVICE_UNAVAILABLE",
                        ex.getMessage(),
                        Instant.now()
                ));
    }

    public record ErrorResponse(
            int status,
            String error,
            String message,
            Instant timestamp
    ) {
    }

    @ExceptionHandler(SchedulerCircuitOpenException.class)
    public ResponseEntity<ErrorResponse> handleCircuitOpen(
            SchedulerCircuitOpenException ex
    ) {
        return ResponseEntity
                .status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(new ErrorResponse(
                        503,
                        "SERVICE_UNAVAILABLE",
                        ex.getMessage(),
                        Instant.now()
                ));
    }
}