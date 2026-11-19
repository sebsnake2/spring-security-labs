package com.example.scheduler.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Optional;

@Service
public class TaskProcessingQueryService {

    private final JdbcTemplate jdbcTemplate;

    public TaskProcessingQueryService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Optional<String> getProcessingStatus(Long taskId) {
        return jdbcTemplate.query("""
                        SELECT task_status
                        FROM processed_task_events
                        WHERE task_id = ?
                        ORDER BY processed_at DESC
                        LIMIT 1
                        """,
                rs -> rs.next()
                        ? Optional.ofNullable(rs.getString("task_status"))
                        : Optional.empty(),
                taskId
        );
    }

    public Optional<Instant> getLastProcessedAt(Long taskId) {
        return jdbcTemplate.query("""
                        SELECT processed_at
                        FROM processed_task_events
                        WHERE task_id = ?
                        ORDER BY processed_at DESC
                        LIMIT 1
                        """,
                rs -> rs.next()
                        ? Optional.of(rs.getTimestamp("processed_at").toInstant())
                        : Optional.empty(),
                taskId
        );
    }

    public long getEventCount(Long taskId) {
        Long count = jdbcTemplate.queryForObject("""
                SELECT COUNT(*)
                FROM processed_task_events
                WHERE task_id = ?
                """, Long.class, taskId);

        return count == null ? 0 : count;
    }
}