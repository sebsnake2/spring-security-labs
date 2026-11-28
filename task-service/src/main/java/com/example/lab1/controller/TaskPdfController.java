package com.example.lab1.controller;

import com.example.lab1.report.TaskPdfResult;
import com.example.lab1.service.TaskPdfService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tasks")
public class TaskPdfController {

    private final TaskPdfService taskPdfService;

    public TaskPdfController(
            TaskPdfService taskPdfService
    ) {
        this.taskPdfService = taskPdfService;
    }

    @GetMapping(
            value = "/{taskId}/pdf",
            produces = MediaType.APPLICATION_PDF_VALUE
    )
    public ResponseEntity<byte[]> getPdf(
            @PathVariable Long taskId
    ) {
        TaskPdfResult result =
                taskPdfService.getOrCreate(taskId);

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\""
                                + result.filename()
                                + "\""
                )
                .header(
                        "X-PDF-SHA256",
                        result.sha256()
                )
                .header(
                        "X-PDF-Generated-Now",
                        Boolean.toString(
                                result.generatedNow()
                        )
                )
                .body(result.content());
    }
}