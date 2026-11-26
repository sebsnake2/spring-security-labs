package com.example.lab1.controller;

import com.example.lab1.dto.TaskDto;
import com.example.lab1.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import com.example.lab1.service.IdempotencyService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.List;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService taskService;
    private final IdempotencyService idempotencyService;

    public TaskController(TaskService taskService, IdempotencyService idempotencyService) {
        this.taskService = taskService;
        this.idempotencyService = idempotencyService;
    }

    @GetMapping
    public List<TaskDto> getAll() {
        return taskService.getAll();
    }

    @GetMapping("/{id}")
    public TaskDto getById(@PathVariable Long id) {
        return taskService.getById(id);
    }

    @PostMapping
    public ResponseEntity<TaskDto> create(
            @Valid @RequestBody TaskDto taskDto,
            @RequestHeader(
                    value = "Idempotency-Key",
                    required = false
            ) String idempotencyKey,
            Authentication authentication
    ) {
        IdempotencyService.Result result =
                idempotencyService.execute(
                        authentication.getName(),
                        idempotencyKey,
                        () -> taskService.create(taskDto)
                );

        return ResponseEntity
                .status(result.status())
                .body(result.body());
    }

    @PutMapping("/{id}")
    public TaskDto update(
            @PathVariable Long id,
            @Valid @RequestBody TaskDto taskDto
    ) {
        return taskService.update(id, taskDto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        taskService.delete(id);
    }
}