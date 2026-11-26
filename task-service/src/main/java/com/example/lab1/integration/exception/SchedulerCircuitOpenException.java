package com.example.lab1.integration.exception;

public class SchedulerCircuitOpenException extends RuntimeException {

    public SchedulerCircuitOpenException(String message, Throwable cause) {
        super(message, cause);
    }
}