package com.example.lab1.report;

import com.example.lab1.entity.Task;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

@Component
public class TaskPrintDtoFactory {

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    private final ZoneId zoneId;

    public TaskPrintDtoFactory(
            @Value("${lab12.pdf.zone}") String zone
    ) {
        this.zoneId = ZoneId.of(zone);
    }

    public TaskPrintDto create(Task task) {
        String createdAt = task.getCreatedAt() == null
                ? "—"
                : task.getCreatedAt().format(FORMATTER);

        String generatedAt = ZonedDateTime
                .now(zoneId)
                .format(FORMATTER);

        return new TaskPrintDto(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getStatus(),
                task.getPriority(),
                createdAt,
                generatedAt,
                zoneId.getId(),
                0,
                1
        );
    }
}