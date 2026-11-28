package com.example.lab1.report;

import java.util.List;

public record TaskReportDto(
        String generatedAt,
        String zone,
        int totalRecords,
        List<TaskReportRowDto> tasks
) {
}