package com.example.lab1.repository;

import com.example.lab1.entity.ImportExecution;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ImportExecutionRepository
        extends JpaRepository<ImportExecution, Long> {

    boolean existsByFileHash(String fileHash);
}