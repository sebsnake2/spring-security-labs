package com.example.lab1.service;

import com.example.lab1.entity.Task;
import com.example.lab1.report.FreeMarkerPdfRenderer;
import com.example.lab1.report.TaskReportDto;
import com.example.lab1.report.TaskReportRowDto;
import com.example.lab1.repository.TaskRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@Service
public class TaskReportService {

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    private final TaskRepository taskRepository;
    private final FreeMarkerPdfRenderer renderer;
    private final int maxRecords;
    private final ZoneId zoneId;

    public TaskReportService(
            TaskRepository taskRepository,
            FreeMarkerPdfRenderer renderer,
            @Value("${lab12.pdf.report-max-records}")
            int maxRecords,
            @Value("${lab12.pdf.zone}")
            String zone
    ) {
        this.taskRepository = taskRepository;
        this.renderer = renderer;
        this.maxRecords = maxRecords;
        this.zoneId = ZoneId.of(zone);

        if (maxRecords <= 0) {
            throw new IllegalArgumentException(
                    "PDF report max records must be greater than zero"
            );
        }
    }

    public byte[] generatePdfReport() {
        long total = taskRepository.count();

        if (total > maxRecords) {
            throw new ResponseStatusException(
                    HttpStatus.UNPROCESSABLE_ENTITY,
                    "PDF report contains too many records. "
                            + "Maximum allowed: "
                            + maxRecords
                            + ", actual: "
                            + total
                            + ". Use CSV export instead."
            );
        }

        List<Task> tasks = taskRepository.findAll(
                PageRequest.of(
                        0,
                        maxRecords,
                        Sort.by(
                                Sort.Direction.ASC,
                                "id"
                        )
                )
        ).getContent();

        List<TaskReportRowDto> rows =
                tasks.stream()
                        .map(this::toRow)
                        .toList();

        TaskReportDto report =
                new TaskReportDto(
                        ZonedDateTime
                                .now(zoneId)
                                .format(FORMATTER),
                        zoneId.getId(),
                        rows.size(),
                        rows
                );

        return renderer.render(
                "tasks-report.ftl",
                Map.of("report", report)
        );
    }

    private TaskReportRowDto toRow(Task task) {
        String createdAt =
                task.getCreatedAt() == null
                        ? "—"
                        : task.getCreatedAt()
                        .format(FORMATTER);

        return new TaskReportRowDto(
                task.getId(),
                task.getTitle(),
                task.getStatus(),
                task.getPriority(),
                createdAt
        );
    }
}