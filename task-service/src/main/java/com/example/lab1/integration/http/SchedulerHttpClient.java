package com.example.lab1.integration.http;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;

import java.time.Instant;

@HttpExchange("/internal/task-processing")
public interface SchedulerHttpClient {

    @GetExchange("/{taskId}/status")
    String getProcessingStatus(@PathVariable("taskId") Long taskId);

    @GetExchange("/{taskId}/last-processed")
    Instant getLastProcessedAt(@PathVariable("taskId") Long taskId);

    @GetExchange("/{taskId}/event-count")
    long getEventCount(@PathVariable("taskId") Long taskId);
}