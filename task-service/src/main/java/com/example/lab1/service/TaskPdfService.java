package com.example.lab1.service;

import com.example.lab1.entity.Task;
import com.example.lab1.entity.TaskPdfDocument;
import com.example.lab1.report.FreeMarkerPdfRenderer;
import com.example.lab1.report.TaskPdfResult;
import com.example.lab1.report.TaskPrintDto;
import com.example.lab1.report.TaskPrintDtoFactory;
import com.example.lab1.repository.TaskPdfDocumentRepository;
import com.example.lab1.repository.TaskRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.HexFormat;
import java.util.Map;

@Service
public class TaskPdfService {

    private final TaskRepository taskRepository;
    private final TaskPdfDocumentRepository pdfRepository;
    private final TaskPrintDtoFactory dtoFactory;
    private final FreeMarkerPdfRenderer renderer;

    public TaskPdfService(
            TaskRepository taskRepository,
            TaskPdfDocumentRepository pdfRepository,
            TaskPrintDtoFactory dtoFactory,
            FreeMarkerPdfRenderer renderer
    ) {
        this.taskRepository = taskRepository;
        this.pdfRepository = pdfRepository;
        this.dtoFactory = dtoFactory;
        this.renderer = renderer;
    }

    @Transactional
    public TaskPdfResult getOrCreate(Long taskId) {
        return pdfRepository.findByTaskId(taskId)
                .map(document -> new TaskPdfResult(
                        document.getPdfContent(),
                        document.getFilename(),
                        document.getContentHash(),
                        false
                ))
                .orElseGet(() -> generate(taskId));
    }

    private TaskPdfResult generate(Long taskId) {
        Task task = taskRepository
                .findById(taskId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Task not found"
                        )
                );

        TaskPrintDto dto = dtoFactory.create(task);

        byte[] content = renderer.render(
                "task-confirmation.ftl",
                Map.of("task", dto)
        );

        String filename =
                "task-" + taskId + "-confirmation.pdf";

        String hash = sha256(content);

        TaskPdfDocument document =
                new TaskPdfDocument();

        document.setTaskId(taskId);
        document.setFilename(filename);
        document.setContentHash(hash);
        document.setPdfContent(content);
        document.setGeneratedAt(LocalDateTime.now());

        pdfRepository.save(document);

        return new TaskPdfResult(
                content,
                filename,
                hash,
                true
        );
    }

    private String sha256(byte[] content) {
        try {
            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            return HexFormat
                    .of()
                    .formatHex(
                            digest.digest(content)
                    );
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException(
                    "SHA-256 is unavailable",
                    ex
            );
        }
    }
}