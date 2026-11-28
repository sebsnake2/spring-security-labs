package com.example.lab1.service;

import com.example.lab1.audit.AuditRevisionEntity;
import com.example.lab1.dto.TaskAuditHistoryDto;
import com.example.lab1.entity.Task;
import jakarta.persistence.EntityManager;
import org.hibernate.envers.AuditReader;
import org.hibernate.envers.AuditReaderFactory;
import org.hibernate.envers.RevisionType;
import org.hibernate.envers.query.AuditEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class TaskAuditService {

    private final EntityManager entityManager;

    public TaskAuditService(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Transactional(readOnly = true)
    public List<TaskAuditHistoryDto> getHistory(Long taskId) {
        AuditReader auditReader =
                AuditReaderFactory.get(entityManager);

        List<?> revisions = auditReader
                .createQuery()
                .forRevisionsOfEntity(
                        Task.class,
                        false,
                        true
                )
                .add(AuditEntity.id().eq(taskId))
                .addOrder(AuditEntity.revisionNumber().asc())
                .getResultList();

        return revisions.stream()
                .map(this::mapRevision)
                .toList();
    }

    private TaskAuditHistoryDto mapRevision(Object result) {
        Object[] data = (Object[]) result;

        Task task = (Task) data[0];
        AuditRevisionEntity revision =
                (AuditRevisionEntity) data[1];
        RevisionType revisionType =
                (RevisionType) data[2];

        return new TaskAuditHistoryDto(
                revision.getId(),
                Instant.ofEpochMilli(revision.getRevisedAt()),
                revision.getRevisedBy(),
                revisionType.name(),
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                String.valueOf(task.getStatus()),
                String.valueOf(task.getPriority()),
                task.getCreatedAt(),
                task.getCreatedBy(),
                task.getUpdatedBy()
        );
    }
}