package com.example.lab1.report;

public record TaskReportRowDto(
        Long id,
        String title,
        String status,
        String priority,
        String createdAt
) {
}