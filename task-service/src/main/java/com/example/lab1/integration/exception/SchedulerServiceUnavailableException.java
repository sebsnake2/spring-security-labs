package com.example.lab1.integration.exception;

public class SchedulerServiceUnavailableException extends RuntimeException {

    public SchedulerServiceUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}