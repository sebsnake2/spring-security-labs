package com.example.lab1.config;

import com.example.lab1.batch.InvalidTaskImportRowException;
import com.example.lab1.batch.TaskImportJobListener;
import com.example.lab1.batch.TaskImportProcessor;
import com.example.lab1.batch.TaskImportRow;
import com.example.lab1.batch.TaskImportSkipListener;
import com.example.lab1.batch.TaskImportWriter;
import com.example.lab1.entity.Task;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.launch.support.JobOperatorFactoryBean;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.infrastructure.item.file.FlatFileItemReader;
import org.springframework.batch.infrastructure.item.file.FlatFileParseException;
import org.springframework.batch.infrastructure.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.batch.infrastructure.item.file.transform.DelimitedLineTokenizer;
import org.springframework.batch.infrastructure.item.file.transform.FieldSet;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.task.SimpleAsyncTaskExecutor;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration(proxyBeanMethods = false)
public class TaskImportJobConfig {

    @Bean
    @StepScope
    public FlatFileItemReader<TaskImportRow> taskImportReader(
            @Value("#{jobParameters['filePath']}")
            String filePath
    ) {
        return new FlatFileItemReaderBuilder<TaskImportRow>()
                .name("taskImportReader")
                .resource(new FileSystemResource(filePath))
                .linesToSkip(1)
                .strict(true)
                .lineMapper(this::mapLine)
                .build();
    }

    private TaskImportRow mapLine(
            String line,
            int lineNumber
    ) {
        DelimitedLineTokenizer tokenizer =
                new DelimitedLineTokenizer();

        tokenizer.setNames(
                "id",
                "title",
                "description",
                "status",
                "priority"
        );

        tokenizer.setStrict(true);

        FieldSet fieldSet = tokenizer.tokenize(line);

        String idValue = fieldSet
                .readString("id")
                .trim();

        Long id = idValue.isBlank()
                ? null
                : Long.valueOf(idValue);

        return new TaskImportRow(
                lineNumber,
                line,
                id,
                fieldSet.readString("title").trim(),
                fieldSet.readString("description").trim(),
                fieldSet.readString("status").trim(),
                fieldSet.readString("priority").trim()
        );
    }

    @Bean
    public Step taskImportStep(
            JobRepository jobRepository,
            PlatformTransactionManager transactionManager,
            FlatFileItemReader<TaskImportRow> taskImportReader,
            TaskImportProcessor processor,
            TaskImportWriter writer,
            TaskImportSkipListener skipListener,
            @Value("${lab11.import.chunk-size}")
            int chunkSize,
            @Value("${lab11.import.skip-limit}")
            int skipLimit
    ) {
        return new StepBuilder(
                "taskImportStep",
                jobRepository
        )
                .<TaskImportRow, Task>chunk(chunkSize)
                .transactionManager(transactionManager)
                .reader(taskImportReader)
                .processor(processor)
                .writer(writer)
                .faultTolerant()
                .skip(InvalidTaskImportRowException.class)
                .skip(FlatFileParseException.class)
                .skipLimit(skipLimit)
                .skipListener(skipListener)
                .build();
    }

    @Bean
    public Job taskImportJob(
            JobRepository jobRepository,
            Step taskImportStep,
            TaskImportJobListener listener
    ) {
        return new JobBuilder(
                "taskImportJob",
                jobRepository
        )
                .start(taskImportStep)
                .listener(listener)
                .build();
    }

    @Bean("lab11JobOperator")
    public JobOperatorFactoryBean lab11JobOperator(
            JobRepository jobRepository
    ) {
        JobOperatorFactoryBean factory =
                new JobOperatorFactoryBean();

        factory.setJobRepository(jobRepository);

        factory.setTaskExecutor(
                new SimpleAsyncTaskExecutor(
                        "lab11-import-"
                )
        );

        return factory;
    }
}