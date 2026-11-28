package com.example.lab1.controller;

import com.example.lab1.service.TaskCsvExportService;
import com.example.lab1.service.TaskReportService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

@RestController
@RequestMapping("/api/admin/reports")
@PreAuthorize("hasRole('ADMIN')")
public class AdminReportController {

    private final TaskReportService taskReportService;
    private final TaskCsvExportService taskCsvExportService;

    public AdminReportController(
            TaskReportService taskReportService,
            TaskCsvExportService taskCsvExportService
    ) {
        this.taskReportService =
                taskReportService;

        this.taskCsvExportService =
                taskCsvExportService;
    }

    @GetMapping(
            value = "/tasks.pdf",
            produces = MediaType.APPLICATION_PDF_VALUE
    )
    public ResponseEntity<byte[]> tasksPdf() {
        byte[] pdf =
                taskReportService.generatePdfReport();

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"tasks-report.pdf\""
                )
                .body(pdf);
    }

    @GetMapping(
            value = "/tasks.csv",
            produces = "text/csv"
    )
    public ResponseEntity<StreamingResponseBody>
    tasksCsv() {

        StreamingResponseBody body =
                taskCsvExportService::writeCsv;

        return ResponseEntity.ok()
                .contentType(
                        MediaType.parseMediaType(
                                "text/csv;charset=UTF-8"
                        )
                )
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"tasks.csv\""
                )
                .body(body);
    }
}