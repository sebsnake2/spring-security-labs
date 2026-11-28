package com.example.lab1.report;

public record TaskPdfResult(
        byte[] content,
        String filename,
        String sha256,
        boolean generatedNow
) {
}