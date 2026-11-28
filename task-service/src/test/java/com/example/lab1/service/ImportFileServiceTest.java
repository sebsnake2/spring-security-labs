package com.example.lab1.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class ImportFileServiceTest {

    @TempDir
    Path tempDir;

    @Test
    void storesValidCsvFile() {
        ImportFileService service =
                new ImportFileService(tempDir.toString());

        MockMultipartFile file =
                new MockMultipartFile(
                        "file",
                        "tasks.csv",
                        "text/csv",
                        """
                        id,title,description,status,priority
                        ,Test task,Description,TODO,HIGH
                        """.getBytes()
                );

        ImportFileService.StoredFile stored =
                service.store(file);

        assertEquals(
                "tasks.csv",
                stored.originalFilename()
        );

        assertEquals(64, stored.sha256().length());
        assertTrue(Files.exists(Path.of(stored.path())));
    }

    @Test
    void rejectsPathTraversal() {
        ImportFileService service =
                new ImportFileService(tempDir.toString());

        MockMultipartFile file =
                new MockMultipartFile(
                        "file",
                        "../evil.csv",
                        "text/csv",
                        "test".getBytes()
                );

        assertThrows(
                ResponseStatusException.class,
                () -> service.store(file)
        );
    }

    @Test
    void rejectsNonCsvFile() {
        ImportFileService service =
                new ImportFileService(tempDir.toString());

        MockMultipartFile file =
                new MockMultipartFile(
                        "file",
                        "tasks.txt",
                        "text/plain",
                        "test".getBytes()
                );

        assertThrows(
                ResponseStatusException.class,
                () -> service.store(file)
        );
    }
}