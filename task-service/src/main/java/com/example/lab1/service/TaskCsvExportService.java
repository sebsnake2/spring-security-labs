package com.example.lab1.service;

import com.example.lab1.entity.Task;
import com.example.lab1.repository.TaskRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;

@Service
public class TaskCsvExportService {

    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern(
                    "yyyy-MM-dd HH:mm:ss"
            );

    private final TaskRepository taskRepository;
    private final int pageSize;

    public TaskCsvExportService(
            TaskRepository taskRepository,
            @Value("${lab12.csv.page-size}")
            int pageSize
    ) {
        if (pageSize <= 0) {
            throw new IllegalArgumentException(
                    "CSV page size must be greater than zero"
            );
        }

        this.taskRepository = taskRepository;
        this.pageSize = pageSize;
    }

    public void writeCsv(
            OutputStream outputStream
    ) throws IOException {
        BufferedWriter writer =
                new BufferedWriter(
                        new OutputStreamWriter(
                                outputStream,
                                StandardCharsets.UTF_8
                        )
                );

        writer.write('\uFEFF');

        writer.write(
                "id,title,description,status,priority,"
                        + "createdAt,createdBy,"
                        + "updatedAt,updatedBy"
        );
        writer.newLine();

        long lastId = 0L;

        while (true) {
            Slice<Task> slice =
                    taskRepository
                            .findByIdGreaterThanOrderByIdAsc(
                                    lastId,
                                    PageRequest.of(
                                            0,
                                            pageSize
                                    )
                            );

            if (!slice.hasContent()) {
                break;
            }

            for (Task task : slice.getContent()) {
                writeTask(writer, task);
                lastId = task.getId();
            }

            writer.flush();

            if (!slice.hasNext()) {
                break;
            }
        }

        writer.flush();
    }

    private void writeTask(
            BufferedWriter writer,
            Task task
    ) throws IOException {
        writer.write(
                task.getId()
                        + ","
                        + csv(task.getTitle())
                        + ","
                        + csv(task.getDescription())
                        + ","
                        + csv(task.getStatus())
                        + ","
                        + csv(task.getPriority())
                        + ","
                        + csv(formatDate(
                        task.getCreatedAt()
                ))
                        + ","
                        + csv(task.getCreatedBy())
                        + ","
                        + csv(formatDate(
                        task.getUpdatedAt()
                ))
                        + ","
                        + csv(task.getUpdatedBy())
        );

        writer.newLine();
    }

    private String formatDate(
            java.time.LocalDateTime value
    ) {
        return value == null
                ? ""
                : value.format(DATE_FORMATTER);
    }

    private String csv(String value) {
        if (value == null) {
            return "\"\"";
        }

        return "\""
                + value.replace(
                "\"",
                "\"\""
        )
                + "\"";
    }
}