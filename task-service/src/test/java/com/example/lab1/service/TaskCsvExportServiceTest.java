package com.example.lab1.service;

import com.example.lab1.entity.Task;
import com.example.lab1.repository.TaskRepository;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.SliceImpl;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

class TaskCsvExportServiceTest {

    private final TaskRepository repository =
            mock(TaskRepository.class);

    @Test
    void exportsCsvAndEscapesSpecialCharacters()
            throws Exception {

        Task task = new Task();

        task.setId(1L);
        task.setTitle("Hello, \"world\"");
        task.setDescription("CSV test");
        task.setStatus("TODO");
        task.setPriority("HIGH");

        PageRequest pageable =
                PageRequest.of(0, 2);

        when(
                repository
                        .findByIdGreaterThanOrderByIdAsc(
                                0L,
                                pageable
                        )
        ).thenReturn(
                new SliceImpl<>(
                        List.of(task),
                        pageable,
                        false
                )
        );

        TaskCsvExportService service =
                new TaskCsvExportService(
                        repository,
                        2
                );

        ByteArrayOutputStream output =
                new ByteArrayOutputStream();

        service.writeCsv(output);

        String csv = output.toString(
                StandardCharsets.UTF_8
        );

        assertTrue(
                csv.contains(
                        "id,title,description,status,priority"
                )
        );

        assertTrue(
                csv.contains(
                        "\"Hello, \"\"world\"\"\""
                )
        );

        assertTrue(
                csv.contains("\"TODO\"")
        );

        assertTrue(
                csv.contains("\"HIGH\"")
        );

        verify(repository)
                .findByIdGreaterThanOrderByIdAsc(
                        0L,
                        pageable
                );
    }
}