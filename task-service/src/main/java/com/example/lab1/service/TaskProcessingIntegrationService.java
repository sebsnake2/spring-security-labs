package com.example.lab1.service;

import com.example.lab1.integration.port.TaskProcessingPort;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class TaskProcessingIntegrationService {

    private final TaskProcessingPort taskProcessingPort;

    public TaskProcessingIntegrationService(
            TaskProcessingPort taskProcessingPort
    ) {
        this.taskProcessingPort = taskProcessingPort;
    }

    public String getProcessingStatus(Long taskId) {
        return taskProcessingPort.getProcessingStatus(taskId);
    }

    public Instant getLastProcessedAt(Long taskId) {
        return taskProcessingPort.getLastProcessedAt(taskId);
    }

    public long getEventCount(Long taskId) {
        return taskProcessingPort.getEventCount(taskId);
    }
}