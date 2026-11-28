package com.example.lab1.service;

import com.example.lab1.entity.TaskPdfDocument;
import com.example.lab1.report.FreeMarkerPdfRenderer;
import com.example.lab1.report.TaskPdfResult;
import com.example.lab1.report.TaskPrintDtoFactory;
import com.example.lab1.repository.TaskPdfDocumentRepository;
import com.example.lab1.repository.TaskRepository;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TaskPdfServiceTest {

    private final TaskRepository taskRepository =
            mock(TaskRepository.class);

    private final TaskPdfDocumentRepository pdfRepository =
            mock(TaskPdfDocumentRepository.class);

    private final TaskPrintDtoFactory dtoFactory =
            mock(TaskPrintDtoFactory.class);

    private final FreeMarkerPdfRenderer renderer =
            mock(FreeMarkerPdfRenderer.class);

    private final TaskPdfService service =
            new TaskPdfService(
                    taskRepository,
                    pdfRepository,
                    dtoFactory,
                    renderer
            );

    @Test
    void returnsStoredPdfWithoutGeneratingNewOne() {
        byte[] content = "existing-pdf".getBytes();

        TaskPdfDocument document =
                new TaskPdfDocument();

        document.setTaskId(15L);
        document.setFilename(
                "task-15-confirmation.pdf"
        );
        document.setContentHash("abc123");
        document.setPdfContent(content);

        when(pdfRepository.findByTaskId(15L))
                .thenReturn(Optional.of(document));

        TaskPdfResult result =
                service.getOrCreate(15L);

        assertArrayEquals(
                content,
                result.content()
        );
        assertEquals(
                "task-15-confirmation.pdf",
                result.filename()
        );
        assertEquals("abc123", result.sha256());
        assertFalse(result.generatedNow());

        verifyNoInteractions(
                taskRepository,
                dtoFactory,
                renderer
        );
    }
}