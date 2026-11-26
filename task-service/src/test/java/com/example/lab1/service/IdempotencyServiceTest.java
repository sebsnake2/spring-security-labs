package com.example.lab1.service;

import com.example.lab1.dto.TaskDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import tools.jackson.databind.json.JsonMapper;

import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import org.mockito.ArgumentMatchers;

@ExtendWith(MockitoExtension.class)
class IdempotencyServiceTest {

    @Mock
    private JdbcTemplate jdbcTemplate;

    @Mock
    private JsonMapper jsonMapper;

    @Mock
    private Supplier<TaskDto> action;

    @Mock
    private TaskDto task;

    private IdempotencyService service;

    @BeforeEach
    void setUp() {
        service = new IdempotencyService(
                jdbcTemplate,
                jsonMapper
        );
    }

    @Test
    void requestWithoutKeyWorksNormally() {
        when(action.get()).thenReturn(task);

        IdempotencyService.Result result =
                service.execute(
                        "user-a",
                        null,
                        action
                );

        assertEquals(201, result.status());
        assertSame(task, result.body());

        verify(action).get();
        verifyNoInteractions(jdbcTemplate);
    }

    @Test
    void firstRequestWithKeyCreatesAndStoresResponse() {
        when(jdbcTemplate.update(
                startsWith("INSERT INTO idempotency_records"),
                eq("user-a"),
                eq("key-1")
        )).thenReturn(1);

        when(action.get()).thenReturn(task);
        when(jsonMapper.writeValueAsString(task))
                .thenReturn("{\"id\":1}");

        when(jdbcTemplate.update(
                startsWith("UPDATE idempotency_records"),
                eq(201),
                eq("{\"id\":1}"),
                eq("user-a"),
                eq("key-1")
        )).thenReturn(1);

        IdempotencyService.Result result =
                service.execute(
                        "user-a",
                        "key-1",
                        action
                );

        assertEquals(201, result.status());
        assertSame(task, result.body());

        verify(action, times(1)).get();
    }

    @Test
    void repeatedKeyReturnsStoredResponseWithoutCreatingAgain() {
        TaskDto storedTask = mock(TaskDto.class);

        IdempotencyService.Result storedResult =
                new IdempotencyService.Result(
                        201,
                        storedTask
                );

        when(jdbcTemplate.update(
                startsWith("INSERT INTO idempotency_records"),
                eq("user-a"),
                eq("key-1")
        )).thenReturn(0);

        when(jdbcTemplate.queryForObject(
                anyString(),
                ArgumentMatchers.<RowMapper<IdempotencyService.Result>>any(),
                eq("user-a"),
                eq("key-1")
        )).thenReturn(storedResult);

        IdempotencyService.Result result =
                service.execute(
                        "user-a",
                        "key-1",
                        action
                );

        assertEquals(201, result.status());
        assertSame(storedTask, result.body());

        verify(action, never()).get();
    }

    @Test
    void sameKeyForDifferentUsersIsProcessedSeparately() {
        when(jdbcTemplate.update(
                startsWith("INSERT INTO idempotency_records"),
                anyString(),
                eq("shared-key")
        )).thenReturn(1);

        when(action.get()).thenReturn(task);
        when(jsonMapper.writeValueAsString(task))
                .thenReturn("{\"id\":1}");

        service.execute(
                "user-a",
                "shared-key",
                action
        );

        service.execute(
                "user-b",
                "shared-key",
                action
        );

        verify(jdbcTemplate).update(
                startsWith("INSERT INTO idempotency_records"),
                eq("user-a"),
                eq("shared-key")
        );

        verify(jdbcTemplate).update(
                startsWith("INSERT INTO idempotency_records"),
                eq("user-b"),
                eq("shared-key")
        );

        verify(action, times(2)).get();
    }

    @Test
    void failedRequestDoesNotStoreSuccessfulResponse() {
        when(jdbcTemplate.update(
                startsWith("INSERT INTO idempotency_records"),
                eq("user-a"),
                eq("key-error")
        )).thenReturn(1);

        when(action.get())
                .thenThrow(new RuntimeException("Create failed"));

        assertThrows(
                RuntimeException.class,
                () -> service.execute(
                        "user-a",
                        "key-error",
                        action
                )
        );

        verify(jsonMapper, never())
                .writeValueAsString(any());

        verify(jdbcTemplate, times(1))
                .update(
                        anyString(),
                        any(Object[].class)
                );
    }
}