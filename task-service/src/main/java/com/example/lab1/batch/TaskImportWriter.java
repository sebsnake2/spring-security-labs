package com.example.lab1.batch;

import com.example.lab1.entity.Task;
import com.example.lab1.repository.TaskRepository;
import org.springframework.batch.infrastructure.item.Chunk;
import org.springframework.batch.infrastructure.item.ItemWriter;
import org.springframework.stereotype.Component;

@Component
public class TaskImportWriter implements ItemWriter<Task> {

    private final TaskRepository taskRepository;

    public TaskImportWriter(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    @Override
    public void write(Chunk<? extends Task> chunk) {
        taskRepository.saveAll(chunk.getItems());
    }
}