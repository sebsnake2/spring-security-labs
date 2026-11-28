package com.example.lab1.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.security.DigestInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.UUID;

@Service
public class ImportFileService {

    private final Path importDirectory;

    public ImportFileService(
            @Value("${lab11.import.directory}")
            String importDirectory
    ) {
        this.importDirectory = Path
                .of(importDirectory)
                .toAbsolutePath()
                .normalize();
    }

    public StoredFile store(MultipartFile file) {
        String originalFilename =
                file.getOriginalFilename();

        validateFilename(originalFilename);

        try {
            Files.createDirectories(importDirectory);

            String storedName =
                    UUID.randomUUID()
                            + "-"
                            + originalFilename;

            Path target = importDirectory
                    .resolve(storedName)
                    .normalize();

            if (!target.startsWith(importDirectory)) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Invalid filename"
                );
            }

            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            try (
                    InputStream input =
                            new DigestInputStream(
                                    file.getInputStream(),
                                    digest
                            )
            ) {
                Files.copy(
                        input,
                        target,
                        StandardCopyOption.REPLACE_EXISTING
                );
            }

            String hash = HexFormat
                    .of()
                    .formatHex(digest.digest());

            return new StoredFile(
                    originalFilename,
                    target.toString(),
                    hash
            );
        } catch (IOException ex) {
            throw new IllegalStateException(
                    "Failed to store import file",
                    ex
            );
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException(
                    "SHA-256 is unavailable",
                    ex
            );
        }
    }

    public void deleteQuietly(String path) {
        try {
            Files.deleteIfExists(Path.of(path));
        } catch (IOException ignored) {
        }
    }

    private void validateFilename(
            String filename
    ) {
        if (filename == null || filename.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Filename is required"
            );
        }

        Path path;

        try {
            path = Path.of(filename);
        } catch (InvalidPathException ex) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid filename"
            );
        }

        if (path.isAbsolute()
                || path.getNameCount() != 1
                || !path.getFileName()
                .toString()
                .equals(filename)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Path traversal is not allowed"
            );
        }

        if (!filename.toLowerCase().endsWith(".csv")) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only CSV files are supported"
            );
        }
    }

    public record StoredFile(
            String originalFilename,
            String path,
            String sha256
    ) {
    }
}