--liquibase formatted sql

--changeset student:010-task-audit-fields

ALTER TABLE tasks
    ADD COLUMN created_by VARCHAR(255) NOT NULL DEFAULT 'SYSTEM';

ALTER TABLE tasks
    ADD COLUMN updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP;

ALTER TABLE tasks
    ADD COLUMN updated_by VARCHAR(255) NOT NULL DEFAULT 'SYSTEM';