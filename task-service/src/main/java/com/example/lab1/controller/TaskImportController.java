package com.example.lab1.controller;

import com.example.lab1.dto.ImportStartResponse;
import com.example.lab1.dto.ImportStatusResponse;
import com.example.lab1.service.TaskImportService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/admin/imports")
@PreAuthorize("hasRole('ADMIN')")
public class TaskImportController {

    private final TaskImportService taskImportService;

    public TaskImportController(
            TaskImportService taskImportService
    ) {
        this.taskImportService = taskImportService;
    }

    @PostMapping(
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<ImportStartResponse> start(
            @RequestPart("file")
            MultipartFile file,
            @RequestParam(
                    defaultValue = "false"
            )
            boolean force
    ) {
        ImportStartResponse response =
                taskImportService.start(
                        file,
                        force
                );

        return ResponseEntity
                .status(HttpStatus.ACCEPTED)
                .body(response);
    }

    @GetMapping("/{executionId}")
    public ImportStatusResponse status(
            @PathVariable Long executionId
    ) {
        return taskImportService
                .getStatus(executionId);
    }
}