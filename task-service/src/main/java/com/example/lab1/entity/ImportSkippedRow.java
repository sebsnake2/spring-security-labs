package com.example.lab1.entity;

import jakarta.persistence.*;
import org.hibernate.envers.AuditTable;
import org.hibernate.envers.Audited;

@Entity
@Table(name = "import_skipped_rows")
@Audited
@AuditTable(value = "import_skipped_rows_aud")
public class ImportSkippedRow extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "import_execution_id", nullable = false)
    private Long importExecutionId;

    @Column(name = "row_number", nullable = false)
    private long rowNumber;

    @Column(name = "raw_line", columnDefinition = "TEXT")
    private String rawLine;

    @Column(nullable = false, length = 500)
    private String reason;

    public Long getId() {
        return id;
    }

    public Long getImportExecutionId() {
        return importExecutionId;
    }

    public void setImportExecutionId(Long importExecutionId) {
        this.importExecutionId = importExecutionId;
    }

    public long getRowNumber() {
        return rowNumber;
    }

    public void setRowNumber(long rowNumber) {
        this.rowNumber = rowNumber;
    }

    public String getRawLine() {
        return rawLine;
    }

    public void setRawLine(String rawLine) {
        this.rawLine = rawLine;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}