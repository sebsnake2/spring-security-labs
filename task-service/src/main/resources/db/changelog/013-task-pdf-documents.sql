--liquibase formatted sql

--changeset student:013-task-pdf-documents
CREATE TABLE task_pdf_documents
(
    id           BIGSERIAL PRIMARY KEY,
    task_id      BIGINT       NOT NULL,
    filename     VARCHAR(255) NOT NULL,
    content_hash VARCHAR(64)  NOT NULL,
    pdf_content  BYTEA        NOT NULL,
    generated_at TIMESTAMP    NOT NULL,

    CONSTRAINT uk_task_pdf_documents_task_id
        UNIQUE (task_id),

    CONSTRAINT fk_task_pdf_documents_task
        FOREIGN KEY (task_id)
            REFERENCES tasks (id)
            ON DELETE CASCADE
);