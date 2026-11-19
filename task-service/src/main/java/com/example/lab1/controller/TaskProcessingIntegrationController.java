package com.example.lab1.controller;

import com.example.lab1.service.TaskProcessingIntegrationService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;

@RestController
@RequestMapping("/api/task-processing")
public class TaskProcessingIntegrationController {

    private final TaskProcessingIntegrationService integrationService;

    public TaskProcessingIntegrationController(
            TaskProcessingIntegrationService integrationService
    ) {
        this.integrationService = integrationService;
    }

    @GetMapping("/{taskId}/status")
    public String getProcessingStatus(@PathVariable Long taskId) {
        return integrationService.getProcessingStatus(taskId);
    }

    @GetMapping("/{taskId}/last-processed")
    public Instant getLastProcessedAt(@PathVariable Long taskId) {
        return integrationService.getLastProcessedAt(taskId);
    }

    @GetMapping("/{taskId}/event-count")
    public long getEventCount(@PathVariable Long taskId) {
        return integrationService.getEventCount(taskId);
    }
}