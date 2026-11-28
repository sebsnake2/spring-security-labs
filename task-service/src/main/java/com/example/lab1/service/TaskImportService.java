package com.example.lab1.service;

import com.example.lab1.dto.ImportStartResponse;
import com.example.lab1.dto.ImportStatusResponse;
import com.example.lab1.entity.ImportExecution;
import com.example.lab1.repository.ImportExecutionRepository;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@Service
public class TaskImportService {

    private final ImportExecutionRepository repository;
    private final ImportFileService fileService;
    private final Job taskImportJob;
    private final JobOperator jobOperator;

    public TaskImportService(
            ImportExecutionRepository repository,
            ImportFileService fileService,
            Job taskImportJob,
            @Qualifier("lab11JobOperator")
            JobOperator jobOperator
    ) {
        this.repository = repository;
        this.fileService = fileService;
        this.taskImportJob = taskImportJob;
        this.jobOperator = jobOperator;
    }

    public ImportStartResponse start(
            MultipartFile file,
            boolean force
    ) {
        ImportFileService.StoredFile stored =
                fileService.store(file);

        if (!force
                && repository.existsByFileHash(
                stored.sha256()
        )) {
            fileService.deleteQuietly(stored.path());

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This file has already been imported"
            );
        }

        ImportExecution execution =
                new ImportExecution();

        execution.setFilename(
                stored.originalFilename()
        );
        execution.setFileHash(stored.sha256());
        execution.setStatus("QUEUED");
        execution.setForceRun(force);

        execution = repository.save(execution);

        JobParameters parameters =
                new JobParametersBuilder()
                        .addLong(
                                "importExecutionId",
                                execution.getId()
                        )
                        .addString(
                                "filePath",
                                stored.path()
                        )
                        .addString(
                                "fileHash",
                                stored.sha256()
                        )
                        .addLong(
                                "runId",
                                System.currentTimeMillis()
                        )
                        .toJobParameters();

        try {
            jobOperator.start(
                    taskImportJob,
                    parameters
            );
        } catch (Exception ex) {
            execution.setStatus("FAILED");
            execution.setErrorMessage(
                    ex.getMessage()
            );

            repository.save(execution);

            throw new IllegalStateException(
                    "Failed to start import",
                    ex
            );
        }

        return new ImportStartResponse(
                execution.getId(),
                "QUEUED"
        );
    }

    public ImportStatusResponse getStatus(
            Long executionId
    ) {
        ImportExecution execution = repository
                .findById(executionId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Import execution not found"
                        )
                );

        return new ImportStatusResponse(
                execution.getId(),
                execution.getFilename(),
                execution.getStatus(),
                execution.getReadCount(),
                execution.getWriteCount(),
                execution.getFilterCount(),
                execution.getSkipCount(),
                execution.getSpringBatchExecutionId(),
                execution.getErrorMessage()
        );
    }
}