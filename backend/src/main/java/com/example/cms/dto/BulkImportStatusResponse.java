package com.example.cms.dto;

import com.example.cms.entity.BulkImportStatus;

import java.time.LocalDateTime;

public class BulkImportStatusResponse {

    private String id;
    private BulkImportStatus status;
    private long totalRecords;
    private long createdRecords;
    private long updatedRecords;
    private long failedRecords;
    private String errorMessage;
    private LocalDateTime createdAt;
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
