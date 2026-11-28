package com.example.lab1.report;

public record TaskPrintDto(
        Long taskId,
        String title,
        String description,
        String status,
        String priority,
        String createdAt,
        String generatedAt,
        String zone,
        int discountPercent,
        int totalItems
) {
}