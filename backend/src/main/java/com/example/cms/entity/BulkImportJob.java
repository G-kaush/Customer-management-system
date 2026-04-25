package com.example.cms.entity;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "bulk_import_jobs")
public class BulkImportJob {

    @Id
    @Column(length = 64)
    private String id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private BulkImportStatus status;

    @Column(name = "total_records", nullable = false)
    private long totalRecords;

    @Column(name = "created_records", nullable = false)
    private long createdRecords;

    @Column(name = "updated_records", nullable = false)
    private long updatedRecords;

    @Column(name = "failed_records", nullable = false)
    private long failedRecords;

    @Column(name = "error_message", length = 1000)
    private String errorMessage;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public BulkImportStatus getStatus() {
        return status;
    }

    public void setStatus(BulkImportStatus status) {
        this.status = status;
    }

    public long getTotalRecords() {
        return totalRecords;
    }

    public void setTotalRecords(long totalRecords) {
        this.totalRecords = totalRecords;
    }

    public long getCreatedRecords() {
        return createdRecords;
    }

    public void setCreatedRecords(long createdRecords) {
        this.createdRecords = createdRecords;
    }

    public long getUpdatedRecords() {
        return updatedRecords;
    }

    public void setUpdatedRecords(long updatedRecords) {
        this.updatedRecords = updatedRecords;
    }

    public long getFailedRecords() {
        return failedRecords;
    }

    public void setFailedRecords(long failedRecords) {
        this.failedRecords = failedRecords;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }
}
