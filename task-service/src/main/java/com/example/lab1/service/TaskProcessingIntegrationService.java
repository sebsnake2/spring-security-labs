package com.example.lab1.service;

import com.example.lab1.integration.port.TaskEventCountLookup;
import com.example.lab1.integration.port.TaskLastProcessedLookup;
import com.example.lab1.integration.port.TaskProcessingStatusLookup;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class TaskProcessingIntegrationService {

    private final TaskProcessingStatusLookup statusLookup;
    private final TaskLastProcessedLookup lastProcessedLookup;
    private final TaskEventCountLookup eventCountLookup;

    public TaskProcessingIntegrationService(
            TaskProcessingStatusLookup statusLookup,
            TaskLastProcessedLookup lastProcessedLookup,
            TaskEventCountLookup eventCountLookup
    ) {
        this.statusLookup = statusLookup;
        this.lastProcessedLookup = lastProcessedLookup;
        this.eventCountLookup = eventCountLookup;
    }

    public String getProcessingStatus(Long taskId) {
        return statusLookup.getProcessingStatus(taskId);
    }

    public Instant getLastProcessedAt(Long taskId) {
        return lastProcessedLookup.getLastProcessedAt(taskId);
    }

    public long getEventCount(Long taskId) {
        return eventCountLookup.getEventCount(taskId);
    }
}