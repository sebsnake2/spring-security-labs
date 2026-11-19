package com.example.lab1.integration.exception;

public class TaskProcessingNotFoundException extends RuntimeException {

    public TaskProcessingNotFoundException(Long taskId, Throwable cause) {
        super("Processing data not found for task " + taskId, cause);
    }
}