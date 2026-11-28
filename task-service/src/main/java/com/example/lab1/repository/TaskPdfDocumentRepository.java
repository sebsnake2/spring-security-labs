package com.example.lab1.repository;

import com.example.lab1.entity.TaskPdfDocument;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TaskPdfDocumentRepository
        extends JpaRepository<TaskPdfDocument, Long> {

    Optional<TaskPdfDocument> findByTaskId(Long taskId);
}