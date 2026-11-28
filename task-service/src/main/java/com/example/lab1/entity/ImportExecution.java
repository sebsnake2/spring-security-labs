package com.example.lab1.entity;

import jakarta.persistence.*;
import org.hibernate.envers.AuditTable;
import org.hibernate.envers.Audited;

@Entity
@Table(name = "import_executions")
@Audited
@AuditTable(value = "import_executions_aud")
public class ImportExecution extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String filename;

    @Column(name = "file_hash", nullable = false, length = 64)
    private String fileHash;

    @Column(nullable = false, length = 32)
    private String status;

    @Column(name = "read_count", nullable = false)
    private int readCount;

    @Column(name = "write_count", nullable = false)
    private int writeCount;

    @Column(name = "filter_count", nullable = false)
    private int filterCount;

    @Column(name = "skip_count", nullable = false)
    private int skipCount;

    @Column(name = "spring_batch_execution_id")
    private Long springBatchExecutionId;

    @Column(name = "force_run", nullable = false)
    private boolean forceRun;

    @Column(name = "error_message", length = 1000)
    private String errorMessage;

    public Long getId() {
        return id;
    }

    public String getFilename() {
        return filename;
    }

    public void setFilename(String filename) {
        this.filename = filename;
    }

    public String getFileHash() {
        return fileHash;
    }

    public void setFileHash(String fileHash) {
        this.fileHash = fileHash;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getReadCount() {
        return readCount;
    }

    public void setReadCount(int readCount) {
        this.readCount = readCount;
    }

    public int getWriteCount() {
        return writeCount;
    }

    public void setWriteCount(int writeCount) {
        this.writeCount = writeCount;
    }

    public int getFilterCount() {
        return filterCount;
    }

    public void setFilterCount(int filterCount) {
        this.filterCount = filterCount;
    }

    public int getSkipCount() {
        return skipCount;
    }

    public void setSkipCount(int skipCount) {
        this.skipCount = skipCount;
    }

    public Long getSpringBatchExecutionId() {
        return springBatchExecutionId;
    }

    public void setSpringBatchExecutionId(Long springBatchExecutionId) {
        this.springBatchExecutionId = springBatchExecutionId;
    }

    public boolean isForceRun() {
        return forceRun;
    }

    public void setForceRun(boolean forceRun) {
        this.forceRun = forceRun;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
}