package com.example.lab1.dto;

public record ImportStatusResponse(
        Long executionId,
        String filename,
        String status,
        int readCount,
        int writeCount,
        int filterCount,
        int skipCount,
        Long springBatchExecutionId,
        String errorMessage
) {
}