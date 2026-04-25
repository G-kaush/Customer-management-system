package com.example.cms.service;

public class BulkChunkResult {

    private final long created;
    private final long updated;
    private final long failed;

    public BulkChunkResult(long created, long updated, long failed) {
        this.created = created;
        this.updated = updated;
        this.failed = failed;
    }

    public long getCreated() {
        return created;
    }

    public long getUpdated() {
        return updated;
    }

    public long getFailed() {
        return failed;
    }
}
