package com.sampmobile.launcher.fedora.api;

public final class ServerLogEntry {
    public final long timestampEpochMillis;
    public final String level;
    public final String message;

    public ServerLogEntry(long timestampEpochMillis, String level, String message) {
        if (timestampEpochMillis < 0) throw new IllegalArgumentException("Invalid log timestamp");
        if (level == null || level.trim().isEmpty()) throw new IllegalArgumentException("level is required");
        if (message == null) throw new IllegalArgumentException("message is required");
        this.timestampEpochMillis = timestampEpochMillis;
        this.level = level;
        this.message = message;
    }
}
