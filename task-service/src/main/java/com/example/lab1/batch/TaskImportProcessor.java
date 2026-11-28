package com.example.lab1.batch;

import com.example.lab1.entity.Task;
import com.example.lab1.repository.TaskRepository;
import org.springframework.batch.infrastructure.item.ItemProcessor;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public class TaskImportProcessor
        implements ItemProcessor<TaskImportRow, Task> {

    private final TaskRepository taskRepository;

    public TaskImportProcessor(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    @Override
    public Task process(TaskImportRow row) {
        validate(row);

        if (row.id() == null) {
            Task task = new Task();
            apply(row, task);
            return task;
        }

        Task existing = taskRepository
                .findById(row.id())
                .orElseThrow(() ->
                        new InvalidTaskImportRowException(
                                "Task " + row.id() + " not found"
                        )
                );

        if (unchanged(existing, row)) {
            return null;
        }

        apply(row, existing);

        return existing;
    }

    private void validate(TaskImportRow row) {
        if (row.title() == null || row.title().isBlank()) {
            throw new InvalidTaskImportRowException(
                    "Title is required"
            );
        }

        if (row.status() == null || row.status().isBlank()) {
            throw new InvalidTaskImportRowException(
                    "Status is required"
            );
        }

        if (row.priority() == null || row.priority().isBlank()) {
            throw new InvalidTaskImportRowException(
                    "Priority is required"
            );
        }
    }

    private boolean unchanged(
            Task task,
            TaskImportRow row
    ) {
        return Objects.equals(task.getTitle(), row.title())
                && Objects.equals(
                task.getDescription(),
                row.description()
        )
                && Objects.equals(task.getStatus(), row.status())
                && Objects.equals(task.getPriority(), row.priority());
    }

    private void apply(
            TaskImportRow row,
            Task task
    ) {
        task.setTitle(row.title());
        task.setDescription(row.description());
        task.setStatus(row.status());
        task.setPriority(row.priority());
    }
}