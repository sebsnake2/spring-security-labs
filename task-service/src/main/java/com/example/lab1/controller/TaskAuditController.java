package com.example.lab1.controller;

import com.example.lab1.dto.TaskAuditHistoryDto;
import com.example.lab1.service.TaskAuditService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/audit/tasks")
public class TaskAuditController {

    private final TaskAuditService taskAuditService;

    public TaskAuditController(
            TaskAuditService taskAuditService
    ) {
        this.taskAuditService = taskAuditService;
    }

    @GetMapping("/{taskId}")
    @PreAuthorize("hasRole('ADMIN')")
    public List<TaskAuditHistoryDto> getTaskHistory(
            @PathVariable Long taskId
    ) {
        return taskAuditService.getHistory(taskId);
    }
}