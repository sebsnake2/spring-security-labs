package com.example.lab1.integration.port;

public interface TaskProcessingPort extends
        TaskProcessingStatusLookup,
        TaskLastProcessedLookup,
        TaskEventCountLookup {
}