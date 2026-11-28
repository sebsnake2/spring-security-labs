package com.example.lab1.batch;

public record TaskImportRow(
        long rowNumber,
        String rawLine,
        Long id,
        String title,
        String description,
        String status,
        String priority
) {
}