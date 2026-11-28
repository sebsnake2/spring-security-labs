package com.example.lab1.service;

import com.example.lab1.report.FreeMarkerPdfRenderer;
import com.example.lab1.repository.TaskRepository;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class TaskReportServiceTest {

    private final TaskRepository repository =
            mock(TaskRepository.class);

    private final FreeMarkerPdfRenderer renderer =
            mock(FreeMarkerPdfRenderer.class);

    @Test
    void rejectsPdfWhenRecordLimitIsExceeded() {
        TaskReportService service =
                new TaskReportService(
                        repository,
                        renderer,
                        3,
                        "Europe/Kyiv"
                );

        when(repository.count())
                .thenReturn(4L);

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        service::generatePdfReport
                );

        assertEquals(
                HttpStatus.UNPROCESSABLE_ENTITY,
                exception.getStatusCode()
        );

        verify(repository).count();
        verifyNoInteractions(renderer);
    }
}