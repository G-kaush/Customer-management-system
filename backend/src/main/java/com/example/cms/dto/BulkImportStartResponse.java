package com.example.cms.dto;

import com.example.cms.entity.BulkImportStatus;

public class BulkImportStartResponse {

    private String jobId;
    private BulkImportStatus status;

    public BulkImportStartResponse(String jobId, BulkImportStatus status) {
        this.jobId = jobId;
        this.status = status;
    }

    public String getJobId() {
        return jobId;
    }

    public BulkImportStatus getStatus() {
        return status;
    }
}
