package com.example.lab1.dto;

import java.time.Instant;
import java.time.LocalDateTime;

public record TaskAuditHistoryDto(
        int revision,
        Instant revisedAt,
        String revisedBy,
        String revisionType,
        Long taskId,
        String title,
        String description,
        String status,
        String priority,
        LocalDateTime createdAt,
        String createdBy,
        String updatedBy
) {
}