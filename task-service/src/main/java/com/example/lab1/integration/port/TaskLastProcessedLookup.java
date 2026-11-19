package com.example.lab1.integration.port;

import java.time.Instant;

public interface TaskLastProcessedLookup {
    Instant getLastProcessedAt(Long taskId);
}