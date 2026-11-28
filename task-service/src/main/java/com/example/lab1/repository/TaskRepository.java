package com.example.lab1.repository;

import com.example.lab1.entity.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {
    Slice<Task> findByIdGreaterThanOrderByIdAsc(
            Long id,
            Pageable pageable
    );
}

