package com.sampmobile.launcher.fedora.api;

public final class BackupRecord {
    public final String id;
    public final long createdAtEpochSeconds;
    public final long sizeBytes;

    public BackupRecord(String id, long createdAtEpochSeconds, long sizeBytes) {
        if (id == null || id.trim().isEmpty()) throw new IllegalArgumentException("id is required");
        if (createdAtEpochSeconds < 0 || sizeBytes < 0) throw new IllegalArgumentException("Invalid backup metadata");
        this.id = id;
        this.createdAtEpochSeconds = createdAtEpochSeconds;
        this.sizeBytes = sizeBytes;
    }
}
