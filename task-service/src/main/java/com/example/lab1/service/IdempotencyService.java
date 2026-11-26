package com.example.lab1.service;

import com.example.lab1.dto.TaskDto;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

import java.util.function.Supplier;

@Service
public class IdempotencyService {

    private final JdbcTemplate jdbcTemplate;
    private final JsonMapper jsonMapper;

    public IdempotencyService(
            JdbcTemplate jdbcTemplate,
            JsonMapper jsonMapper
    ) {
        this.jdbcTemplate = jdbcTemplate;
        this.jsonMapper = jsonMapper;
    }

    @Transactional
    public Result execute(
            String userId,
            String idempotencyKey,
            Supplier<TaskDto> action
    ) {
        if (idempotencyKey == null) {
            return new Result(
                    HttpStatus.CREATED.value(),
                    action.get()
            );
        }

        if (idempotencyKey.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Idempotency-Key must not be blank"
            );
        }

        if (idempotencyKey.length() > 255) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Idempotency-Key is too long"
            );
        }

        int inserted = jdbcTemplate.update("""
                INSERT INTO idempotency_records
                    (user_id, idempotency_key, completed)
                VALUES (?, ?, FALSE)
                ON CONFLICT (user_id, idempotency_key) DO NOTHING
                """,
                userId,
                idempotencyKey
        );

        if (inserted == 0) {
            return loadStoredResponse(userId, idempotencyKey);
        }

        TaskDto created = action.get();
        String responseBody = serialize(created);

        jdbcTemplate.update("""
                UPDATE idempotency_records
                SET response_status = ?,
                    response_body = ?,
                    completed = TRUE,
                    updated_at = CURRENT_TIMESTAMP
                WHERE user_id = ?
                  AND idempotency_key = ?
                """,
                HttpStatus.CREATED.value(),
                responseBody,
                userId,
                idempotencyKey
        );

        return new Result(
                HttpStatus.CREATED.value(),
                created
        );
    }

    private Result loadStoredResponse(
            String userId,
            String idempotencyKey
    ) {
        return jdbcTemplate.queryForObject("""
                        SELECT response_status,
                               response_body,
                               completed
                        FROM idempotency_records
                        WHERE user_id = ?
                          AND idempotency_key = ?
                        """,
                (rs, rowNum) -> {
                    if (!rs.getBoolean("completed")) {
                        throw new IllegalStateException(
                                "Idempotency request is not completed"
                        );
                    }

                    return new Result(
                            rs.getInt("response_status"),
                            deserialize(rs.getString("response_body"))
                    );
                },
                userId,
                idempotencyKey
        );
    }

    private String serialize(TaskDto taskDto) {
        try {
            return jsonMapper.writeValueAsString(taskDto);
        } catch (JacksonException ex) {
            throw new IllegalStateException(
                    "Failed to serialize idempotent response",
                    ex
            );
        }
    }

    private TaskDto deserialize(String json) {
        try {
            return jsonMapper.readValue(json, TaskDto.class);
        } catch (JacksonException ex) {
            throw new IllegalStateException(
                    "Failed to deserialize idempotent response",
                    ex
            );
        }
    }

    public record Result(
            int status,
            TaskDto body
    ) {
    }
}