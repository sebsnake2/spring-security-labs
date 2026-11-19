package com.example.scheduler.controller;

import com.example.scheduler.service.TaskProcessingQueryService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;

@RestController
@RequestMapping("/internal/task-processing")
public class TaskProcessingController {

    private final TaskProcessingQueryService queryService;

    public TaskProcessingController(TaskProcessingQueryService queryService) {
        this.queryService = queryService;
    }

    @GetMapping("/{taskId}/status")
    public String getProcessingStatus(@PathVariable Long taskId) {
        return queryService.getProcessingStatus(taskId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Task processing data not found"
                ));
    }

    @GetMapping("/{taskId}/last-processed")
    public Instant getLastProcessedAt(@PathVariable Long taskId) {
        return queryService.getLastProcessedAt(taskId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Task processing data not found"
                ));
    }

    @GetMapping("/{taskId}/event-count")
    public long getEventCount(@PathVariable Long taskId) {
        long count = queryService.getEventCount(taskId);

        if (count == 0) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Task processing data not found"
            );
        }

        return count;
    }
}