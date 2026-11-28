package com.example.lab1.batch;

import com.example.lab1.entity.Task;
import com.example.lab1.repository.TaskRepository;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TaskImportProcessorTest {

    private final TaskRepository repository =
            mock(TaskRepository.class);

    private final TaskImportProcessor processor =
            new TaskImportProcessor(repository);

    @Test
    void createsNewTaskWhenIdIsMissing() throws Exception {
        TaskImportRow row = new TaskImportRow(
                2,
                ",New task,Imported,TODO,HIGH",
                null,
                "New task",
                "Imported",
                "TODO",
                "HIGH"
        );

        Task result = processor.process(row);

        assertNotNull(result);
        assertEquals("New task", result.getTitle());
        assertEquals("Imported", result.getDescription());
        assertEquals("TODO", result.getStatus());
        assertEquals("HIGH", result.getPriority());

        verifyNoInteractions(repository);
    }

    @Test
    void updatesExistingTask() throws Exception {
        Task existing = new Task();

        existing.setTitle("Old");
        existing.setDescription("Old description");
        existing.setStatus("TODO");
        existing.setPriority("LOW");

        when(repository.findById(10L))
                .thenReturn(Optional.of(existing));

        TaskImportRow row = new TaskImportRow(
                3,
                "10,Updated,Changed,DONE,HIGH",
                10L,
                "Updated",
                "Changed",
                "DONE",
                "HIGH"
        );

        Task result = processor.process(row);

        assertSame(existing, result);
        assertEquals("Updated", result.getTitle());
        assertEquals("DONE", result.getStatus());
        assertEquals("HIGH", result.getPriority());
    }

    @Test
    void unchangedTaskIsFiltered() throws Exception {
        Task existing = new Task();

        existing.setTitle("Same");
        existing.setDescription("Same description");
        existing.setStatus("TODO");
        existing.setPriority("HIGH");

        when(repository.findById(10L))
                .thenReturn(Optional.of(existing));

        TaskImportRow row = new TaskImportRow(
                4,
                "10,Same,Same description,TODO,HIGH",
                10L,
                "Same",
                "Same description",
                "TODO",
                "HIGH"
        );

        Task result = processor.process(row);

        assertNull(result);
    }

    @Test
    void invalidRowIsRejected() {
        TaskImportRow row = new TaskImportRow(
                5,
                ",,,TODO,HIGH",
                null,
                "",
                "",
                "TODO",
                "HIGH"
        );

        assertThrows(
                InvalidTaskImportRowException.class,
                () -> processor.process(row)
        );
    }
}