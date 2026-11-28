package com.example.lab1.repository;

import com.example.lab1.entity.ImportSkippedRow;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ImportSkippedRowRepository
        extends JpaRepository<ImportSkippedRow, Long> {
}