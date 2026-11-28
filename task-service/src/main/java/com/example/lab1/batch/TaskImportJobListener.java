package com.example.lab1.batch;

import com.example.lab1.config.AuditIdentityContext;
import com.example.lab1.entity.ImportExecution;
import com.example.lab1.repository.ImportExecutionRepository;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.listener.JobExecutionListener;
import org.springframework.batch.core.step.StepExecution;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.stream.Collectors;

@Component
public class TaskImportJobListener
        implements JobExecutionListener {

    private final ImportExecutionRepository repository;

    public TaskImportJobListener(
            ImportExecutionRepository repository
    ) {
        this.repository = repository;
    }

    @Override
    public void beforeJob(JobExecution jobExecution) {
        AuditIdentityContext.set("IMPORT");

        Long importExecutionId = jobExecution
                .getJobParameters()
                .getLong("importExecutionId");

        ImportExecution execution = repository
                .findById(importExecutionId)
                .orElseThrow();

        execution.setStatus("RUNNING");
        execution.setSpringBatchExecutionId(
                jobExecution.getId()
        );

        repository.save(execution);
    }

    @Override
    public void afterJob(JobExecution jobExecution) {
        try {
            Long importExecutionId = jobExecution
                    .getJobParameters()
                    .getLong("importExecutionId");

            ImportExecution execution = repository
                    .findById(importExecutionId)
                    .orElseThrow();

            long readCount = jobExecution
                    .getStepExecutions()
                    .stream()
                    .mapToLong(StepExecution::getReadCount)
                    .sum();

            long writeCount = jobExecution
                    .getStepExecutions()
                    .stream()
                    .mapToLong(StepExecution::getWriteCount)
                    .sum();

            long filterCount = jobExecution
                    .getStepExecutions()
                    .stream()
                    .mapToLong(StepExecution::getFilterCount)
                    .sum();

            long skipCount = jobExecution
                    .getStepExecutions()
                    .stream()
                    .mapToLong(step ->
                            step.getReadSkipCount()
                                    + step.getProcessSkipCount()
                                    + step.getWriteSkipCount()
                    )
                    .sum();

            execution.setReadCount(
                    Math.toIntExact(readCount)
            );
            execution.setWriteCount(
                    Math.toIntExact(writeCount)
            );
            execution.setFilterCount(
                    Math.toIntExact(filterCount)
            );
            execution.setSkipCount(
                    Math.toIntExact(skipCount)
            );

            if (jobExecution.getStatus()
                    == BatchStatus.COMPLETED) {
                execution.setStatus("COMPLETED");
                execution.setErrorMessage(null);
            } else {
                execution.setStatus("FAILED");

                String error = jobExecution
                        .getAllFailureExceptions()
                        .stream()
                        .map(Throwable::getMessage)
                        .filter(Objects::nonNull)
                        .collect(Collectors.joining(" | "));

                if (error.length() > 1000) {
                    error = error.substring(0, 1000);
                }

                execution.setErrorMessage(error);
            }

            repository.save(execution);
        } finally {
            AuditIdentityContext.clear();
        }
    }
}