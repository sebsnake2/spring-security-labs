package com.example.lab1.batch;

import com.example.lab1.entity.ImportSkippedRow;
import com.example.lab1.entity.Task;
import com.example.lab1.repository.ImportSkippedRowRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.listener.SkipListener;
import org.springframework.batch.infrastructure.item.file.FlatFileParseException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
@StepScope
public class TaskImportSkipListener
        implements SkipListener<TaskImportRow, Task> {

    private static final Logger log =
            LoggerFactory.getLogger(TaskImportSkipListener.class);

    private final ImportSkippedRowRepository repository;
    private final Long importExecutionId;

    public TaskImportSkipListener(
            ImportSkippedRowRepository repository,
            @Value("#{jobParameters['importExecutionId']}")
            Long importExecutionId
    ) {
        this.repository = repository;
        this.importExecutionId = importExecutionId;
    }

    @Override
    public void onSkipInRead(Throwable throwable) {
        long rowNumber = -1;
        String rawLine = null;

        if (throwable instanceof FlatFileParseException ex) {
            rowNumber = ex.getLineNumber();
            rawLine = ex.getInput();
        }

        saveSkip(
                rowNumber,
                rawLine,
                throwable.getMessage()
        );
    }

    @Override
    public void onSkipInProcess(
            TaskImportRow item,
            Throwable throwable
    ) {
        saveSkip(
                item.rowNumber(),
                item.rawLine(),
                throwable.getMessage()
        );
    }

    @Override
    public void onSkipInWrite(
            Task item,
            Throwable throwable
    ) {
        saveSkip(
                -1,
                null,
                throwable.getMessage()
        );
    }

    private void saveSkip(
            long rowNumber,
            String rawLine,
            String reason
    ) {
        log.warn(
                "CSV row skipped: row={}, reason={}",
                rowNumber,
                reason
        );

        ImportSkippedRow skippedRow =
                new ImportSkippedRow();

        skippedRow.setImportExecutionId(importExecutionId);
        skippedRow.setRowNumber(rowNumber);
        skippedRow.setRawLine(rawLine);
        skippedRow.setReason(
                reason == null ? "Unknown error" : reason
        );

        repository.save(skippedRow);
    }
}